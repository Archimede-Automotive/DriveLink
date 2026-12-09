package com.archimede.drivelink

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

internal data class Report(
    val manufacturer: String, val model: String, val sdk: Int, val release: String,
    val abis: String, val ramMiB: Long?, val classic: Boolean, val le: Boolean,
    val adapter: AdapterState, val pairedCount: Int?,
    val media: List<MediaCandidate>?, val mediaPartial: Boolean,
    val pairedDevices: List<PairedDevice>? = null,
    val audioOutputObserved: Int = 0, val headsetObserved: Int = 0,
    val legacyMedia: List<MediaCandidate> = emptyList()
) {
    // No serial, MAC, names of paired devices, contacts or logs.
    fun export(): String = buildString {
        appendLine("DriveLink ${BuildConfig.VERSION_NAME} — Diagnostica")
        appendLine("Produttore: $manufacturer")
        appendLine("Modello: $model")
        appendLine("Android: $release (SDK $sdk)")
        appendLine("ABI: $abis")
        appendLine("RAM MiB: ${ramMiB ?: "Non rilevata"}")
        appendLine("Bluetooth feature: $classic; BLE: $le")
        appendLine("Adapter: ${adapter.label}")
        appendLine("Associati (stack Android): ${pairedLabel(adapter, pairedCount)}")
        appendLine("Servizi media visibili: ${media?.size ?: "Non verificabile"}; ricerca parziale: $mediaPartial")
        media.orEmpty().forEach { appendLine("${it.packageName}/${it.className}") }
        appendLine("MediaBrowser legacy candidati al test: ${legacyMedia.size}")
        appendLine("A2DP uscita (osservati): ${audioOutputObserved.takeIf { it > 0 } ?: "Non verificabile"}")
        appendLine("Headset locale (osservati): ${headsetObserved.takeIf { it > 0 } ?: "Non verificabile"}")
        appendLine("A2DP Sink / AVRCP Controller / HFP Client / PBAP Client: non verificati")
        appendLine("Visibilità di un servizio non dimostra accessibilità o supporto Bluetooth.")
    }
}

internal fun hasConnectPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < 31 || context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
internal suspend fun collectReport(context: Context): Report {
    val pm = context.packageManager
    val adapter = runCatching { context.getSystemService(BluetoothManager::class.java)?.adapter }.getOrNull()
    val allowed = hasConnectPermission(context)
    val enabled = if (allowed) runCatching { adapter?.isEnabled }.getOrNull() else null
    val state = adapterState(adapter != null, allowed, enabled)
    val bonded = if (state == AdapterState.ENABLED) runCatching { adapter?.bondedDevices }.getOrNull() else null
    val count = bonded?.size
    val audio = if (adapter != null && state == AdapterState.ENABLED) connectedPublicProfile(context, adapter, BluetoothProfile.A2DP) else emptySet()
    val headset = if (adapter != null && state == AdapterState.ENABLED) connectedPublicProfile(context, adapter, BluetoothProfile.HEADSET) else emptySet()
    // Names are visible only in this foreground UI, never exported or persisted.
    val paired = bonded?.map { device ->
        val name = runCatching { device.name }.getOrNull()
        PairedDevice(deviceLabel(name), deviceIcon(runCatching { device.bluetoothClass?.majorDeviceClass }.getOrNull()), device in audio, device in headset)
    }?.sortedBy { it.label.lowercase(java.util.Locale.ROOT) }
    val ram = runCatching {
        val info = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java)?.let { it.getMemoryInfo(info); info.totalMem / 1048576 }
    }.getOrNull()
    var successes = 0
    val legacy = mutableListOf<MediaCandidate>()
    val candidates = mediaActions.flatMap { action ->
        runCatching {
            pm.queryIntentServices(Intent(action), 0).mapNotNull { it.serviceInfo }
                .filter { it.exported && it.enabled }
                .map { MediaCandidate(it.packageName, it.name) }
        }.onSuccess { found ->
            successes++
            if(action == LEGACY_MEDIA_ACTION) legacy.addAll(found)
        }.getOrDefault(emptyList())
    }
    return Report(Build.MANUFACTURER, Build.MODEL, Build.VERSION.SDK_INT,
        Build.VERSION.RELEASE, Build.SUPPORTED_ABIS.joinToString(), ram,
        pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH),
        pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE), state, count,
        if (successes == 0) null else distinctCandidates(candidates), successes < mediaActions.size, paired, audio.size, headset.size, distinctCandidates(legacy))
}
