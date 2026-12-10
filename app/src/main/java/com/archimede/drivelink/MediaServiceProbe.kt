package com.archimede.drivelink

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.browse.MediaBrowser
import android.media.session.MediaController
import android.media.session.PlaybackState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal const val LEGACY_MEDIA_ACTION = "android.media.browse.MediaBrowserService"

// Explicit foreground diagnostic only. Does not subscribe to a library,
// request audio focus, call transport controls, or retain session tokens.
internal suspend fun probeMediaService(context: Context, candidate: MediaCandidate): MediaProbeResult =
    withContext(Dispatchers.Main.immediate) {
        val eligible = withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager.queryIntentServices(Intent(LEGACY_MEDIA_ACTION), 0)
                    .mapNotNull { it.serviceInfo }
                    .any { it.exported && it.enabled && it.packageName == candidate.packageName && it.name == candidate.className }
            }.getOrDefault(false)
        }
        if(!eligible) return@withContext MediaProbeResult(candidate, MediaProbeStatus.UNAVAILABLE)
        val result = CompletableDeferred<MediaProbeResult>()
        var browser: MediaBrowser? = null
        val callback = object : MediaBrowser.ConnectionCallback() {
            override fun onConnected() {
                if(result.isCompleted) return
                val observed = runCatching {
                    val current = checkNotNull(browser)
                    val controller = MediaController(context, current.sessionToken)
                    if(controller.packageName!=candidate.packageName) return@runCatching MediaProbeResult(candidate,MediaProbeStatus.ERROR)
                    val metadata = runCatching { controller.metadata != null }.getOrNull()
                    val stateRead = runCatching { controller.playbackState }
                    val state = stateRead.getOrNull()
                    val actions = state?.actions
                    MediaProbeResult(candidate, MediaProbeStatus.ACCESSIBLE, metadata,
                        if(stateRead.isSuccess) state != null else null,
                        advertisesTransport(actions,PlaybackState.ACTION_PLAY,PlaybackState.ACTION_PLAY_PAUSE),
                        advertisesTransport(actions,PlaybackState.ACTION_PAUSE,PlaybackState.ACTION_PLAY_PAUSE),
                        actions?.let { it and PlaybackState.ACTION_SKIP_TO_NEXT != 0L },
                        actions?.let { it and PlaybackState.ACTION_SKIP_TO_PREVIOUS != 0L })
                }.getOrElse { MediaProbeResult(candidate, MediaProbeStatus.ERROR) }
                result.complete(observed)
            }
            override fun onConnectionFailed() {
                result.complete(MediaProbeResult(candidate, MediaProbeStatus.REJECTED))
            }
            override fun onConnectionSuspended() {
                result.complete(MediaProbeResult(candidate, MediaProbeStatus.SUSPENDED))
            }
        }
        try {
            val started = runCatching {
                browser = MediaBrowser(context, ComponentName(candidate.packageName,candidate.className),callback,null)
                checkNotNull(browser).connect()
            }
            if(started.isFailure) MediaProbeResult(candidate, MediaProbeStatus.ERROR)
            else withTimeoutOrNull(5000L) { result.await() } ?: MediaProbeResult(candidate, MediaProbeStatus.TIMEOUT)
        } finally {
            result.cancel()
            runCatching { browser?.disconnect() }
            browser = null
        }
    }
