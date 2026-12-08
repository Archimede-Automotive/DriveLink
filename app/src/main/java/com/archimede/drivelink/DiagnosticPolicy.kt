package com.archimede.drivelink

internal enum class AdapterState(val label: String) {
    ABSENT("Non rilevato"), PERMISSION_REQUIRED("Permesso necessario"),
    ENABLED("Attivo"), DISABLED("Disattivato"), UNKNOWN("Non verificabile")
}

internal fun adapterState(present: Boolean, allowed: Boolean, enabled: Boolean?): AdapterState = when {
    !present -> AdapterState.ABSENT
    !allowed -> AdapterState.PERMISSION_REQUIRED
    enabled == true -> AdapterState.ENABLED
    enabled == false -> AdapterState.DISABLED
    else -> AdapterState.UNKNOWN
}

internal fun pairedLabel(state: AdapterState, count: Int?): String =
    if (state == AdapterState.ENABLED && count != null && count >= 0) count.toString()
    else "Non verificabile"

internal val mediaActions = listOf(
    "android.media.browse.MediaBrowserService",
    "androidx.media3.session.MediaSessionService",
    "androidx.media3.session.MediaLibraryService"
)

internal data class MediaCandidate(val packageName: String, val className: String)
internal fun distinctCandidates(items: List<MediaCandidate>): List<MediaCandidate> =
    items.distinct().sortedWith(compareBy({ it.packageName }, { it.className }))
