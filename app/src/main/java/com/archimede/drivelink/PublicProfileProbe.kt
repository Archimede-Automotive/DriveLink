package com.archimede.drivelink

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

// Only positive observations from public local-role profiles. Empty/error/timeout
// never establish that a device is disconnected or that a car role is unsupported.
@SuppressLint("MissingPermission")
internal suspend fun connectedPublicProfile(
    context: Context, adapter: BluetoothAdapter, profile: Int
): Set<BluetoothDevice> {
    if (!hasConnectPermission(context)) return emptySet()
    val state = runCatching { adapter.getProfileConnectionState(profile) }.getOrNull()
    if (state != BluetoothProfile.STATE_CONNECTED) return emptySet()
    return withTimeoutOrNull(1500L) {
        withContext(Dispatchers.Main.immediate) {
            suspendCancellableCoroutine<Set<BluetoothDevice>> { continuation ->
                val listener = object : BluetoothProfile.ServiceListener {
                    override fun onServiceConnected(id: Int, proxy: BluetoothProfile) {
                        // Also close a late callback after cancellation/timeout.
                        val observed = try {
                            if (continuation.isActive && id == profile && hasConnectPermission(context))
                                runCatching { proxy.connectedDevices.toSet() }.getOrDefault(emptySet())
                            else emptySet()
                        } finally {
                            runCatching { adapter.closeProfileProxy(id, proxy) }
                        }
                        if (continuation.isActive) continuation.resume(observed)
                    }
                    override fun onServiceDisconnected(id: Int) {
                        if (continuation.isActive) continuation.resume(emptySet())
                    }
                }
                val accepted = runCatching { adapter.getProfileProxy(context, listener, profile) }.getOrDefault(false)
                if (!accepted && continuation.isActive) continuation.resume(emptySet())
            }
        }
    } ?: emptySet()
}
