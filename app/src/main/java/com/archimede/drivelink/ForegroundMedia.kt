package com.archimede.drivelink

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.browse.MediaBrowser
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class MediaCommand(val label: String, val mask: Long) {
    PREVIOUS("Brano precedente", PlaybackState.ACTION_SKIP_TO_PREVIOUS),
    PLAY("Riproduci", PlaybackState.ACTION_PLAY),
    PAUSE("Pausa", PlaybackState.ACTION_PAUSE),
    NEXT("Brano successivo", PlaybackState.ACTION_SKIP_TO_NEXT)
}
internal fun allowsMediaCommand(connected: Boolean, state: Int?, actions: Long, command: MediaCommand): Boolean =
    connected && state != null && state != PlaybackState.STATE_ERROR && state != PlaybackState.STATE_NONE &&
        actions and command.mask != 0L
internal data class MediaSnapshot(
    val candidate: MediaCandidate? = null,
    val connected: Boolean = false,
    val connecting: Boolean = false,
    val status: String = "Sessione non collegata",
    val title: String? = null,
    val artist: String? = null,
    val state: Int? = null,
    val actions: Long = 0L
) {
    fun allows(command: MediaCommand) = allowsMediaCommand(connected, state, actions, command)
    val playCommand get() = if(state == PlaybackState.STATE_PLAYING) MediaCommand.PAUSE else MediaCommand.PLAY
}

// Owned by the foreground Music page. No subscription, focus, autoplay, logs, or persistence.
internal class ForegroundMedia(private val context: Context) {
    var snapshot by mutableStateOf(MediaSnapshot())
        private set
    private val handler = Handler(Looper.getMainLooper())
    private var browser: MediaBrowser? = null
    private var controller: MediaController? = null
    private var callback: MediaController.Callback? = null
    private var timeout: Runnable? = null
    private var generation = 0L

    fun close() {
        generation++
        timeout?.let { handler.removeCallbacks(it) }
        timeout = null
        callback?.let { runCatching { controller?.unregisterCallback(it) } }
        callback = null
        controller = null
        runCatching { browser?.disconnect() }
        browser = null
        snapshot = MediaSnapshot()
    }
    private fun fail(request: Long, message: String) {
        if(request != generation) return
        close()
        snapshot = MediaSnapshot(status = message)
    }
    suspend fun connect(candidate: MediaCandidate) {
        close()
        val request = generation
        snapshot = MediaSnapshot(candidate = candidate, connecting = true, status = "Connessione in corso")
        val eligible = withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager.queryIntentServices(Intent(LEGACY_MEDIA_ACTION), 0)
                    .mapNotNull { it.serviceInfo }
                    .any { it.exported && it.enabled && it.packageName == candidate.packageName && it.name == candidate.className }
            }.getOrDefault(false)
        }
        if(request != generation) return
        if(!eligible) { fail(request, "Servizio non disponibile"); return }
        val connection = object : MediaBrowser.ConnectionCallback() {
            override fun onConnected() {
                if(request != generation) return
                timeout?.let { handler.removeCallbacks(it) }
                timeout = null
                runCatching {
                    val session = MediaController(context, checkNotNull(browser).sessionToken)
                    check(session.packageName == candidate.packageName)
                    controller = session
                    val observer = object : MediaController.Callback() {
                        override fun onPlaybackStateChanged(state: PlaybackState?) { refresh(request) }
                        override fun onMetadataChanged(metadata: MediaMetadata?) { refresh(request) }
                        override fun onSessionDestroyed() { fail(request, "Sessione terminata") }
                    }
                    callback = observer
                    session.registerCallback(observer, handler)
                    refresh(request)
                }.onFailure { fail(request, "Sessione non accessibile") }
            }
            override fun onConnectionFailed() { fail(request, "Connessione rifiutata") }
            override fun onConnectionSuspended() { fail(request, "Connessione interrotta") }
        }
        runCatching {
            browser = MediaBrowser(context, ComponentName(candidate.packageName, candidate.className), connection, null)
            val deadline = Runnable { fail(request, "Nessuna risposta dal servizio") }
            timeout = deadline
            handler.postDelayed(deadline, 5000L)
            checkNotNull(browser).connect()
        }.onFailure { fail(request, "Connessione non riuscita") }
    }
    private fun refresh(request: Long) {
        if(request != generation) return
        val session = controller ?: return
        runCatching {
            val state = session.playbackState
            val metadata = session.metadata
            fun clean(key: String) = metadata?.getString(key)?.filterNot { it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt() }?.trim()?.take(160)?.takeIf { it.isNotBlank() }
            snapshot = snapshot.copy(connected = true, connecting = false,
                status = if(state?.state == PlaybackState.STATE_PLAYING) "In riproduzione" else "Sessione collegata",
                title = clean(MediaMetadata.METADATA_KEY_TITLE) ?: clean(MediaMetadata.METADATA_KEY_DISPLAY_TITLE),
                artist = clean(MediaMetadata.METADATA_KEY_ARTIST),
                state = state?.state, actions = state?.actions ?: 0L)
        }.onFailure { fail(request, "Stato della sessione non accessibile") }
    }
    fun command(command: MediaCommand) {
        val session = controller ?: return
        val request = generation
        runCatching {
            val state = session.playbackState
            if(!allowsMediaCommand(snapshot.connected, state?.state, state?.actions ?: 0L, command)) {
                refresh(request)
                return
            }
            when(command) {
                MediaCommand.PREVIOUS -> session.transportControls.skipToPrevious()
                MediaCommand.PLAY -> session.transportControls.play()
                MediaCommand.PAUSE -> session.transportControls.pause()
                MediaCommand.NEXT -> session.transportControls.skipToNext()
            }
        }.onFailure { fail(request, "Comando non disponibile") }
    }
}
