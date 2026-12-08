package com.archimede.drivelink

internal data class PairedDevice(
    val label: String, val icon: DeviceIcon,
    val audioOutput: Boolean = false, val localHeadset: Boolean = false
) {
    val confirmedConnected: Boolean get() = audioOutput || localHeadset
    val connectionLabel: String get() = when {
        audioOutput && localHeadset -> "Connesso · A2DP / headset locali"
        audioOutput -> "Connesso · A2DP uscita"
        localHeadset -> "Connesso · headset locale"
        else -> "Associato · connessione non verificata"
    }
}
internal enum class DeviceIcon { PHONE, AUDIO, OTHER }
internal fun deviceLabel(name: String?): String =
    name.orEmpty().filterNot { it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt() }.trim().take(100)
        .ifBlank { "Dispositivo Bluetooth" }
// BluetoothClass.Device.Major: PHONE=0x200, AUDIO_VIDEO=0x400.
internal fun deviceIcon(major: Int?): DeviceIcon = when (major) {
    0x200 -> DeviceIcon.PHONE
    0x400 -> DeviceIcon.AUDIO
    else -> DeviceIcon.OTHER
}
