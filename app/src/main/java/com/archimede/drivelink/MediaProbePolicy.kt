package com.archimede.drivelink

internal enum class MediaProbeStatus(val label: String) {
    ACCESSIBLE("Sessione accessibile"), REJECTED("Connessione rifiutata o fallita"),
    TIMEOUT("Nessuna risposta entro 5 s"), UNAVAILABLE("Servizio non più disponibile"),
    ERROR("Sessione non verificabile"), SUSPENDED("Connessione interrotta")
}

internal data class MediaProbeResult(
    val candidate: MediaCandidate, val status: MediaProbeStatus,
    val metadataPresent: Boolean? = null, val playbackStatePresent: Boolean? = null,
    val playAdvertised: Boolean? = null, val pauseAdvertised: Boolean? = null,
    val nextAdvertised: Boolean? = null, val previousAdvertised: Boolean? = null
) {
    private fun flag(value: Boolean?) = when(value) { true -> "sì"; false -> "no"; null -> "non verificabile" }
    fun export(): String = buildString {
        appendLine("${candidate.packageName}/${candidate.className}: ${status.label}")
        if(status == MediaProbeStatus.ACCESSIBLE) {
            appendLine("Metadati presenti: ${flag(metadataPresent)}; stato playback presente: ${flag(playbackStatePresent)}")
            appendLine("Azioni dichiarate: play=${flag(playAdvertised)}, pause=${flag(pauseAdvertised)}, next=${flag(nextAdvertised)}, previous=${flag(previousAdvertised)}")
        }
        appendLine("Snapshot diagnostico; nessun comando provato, origine smartphone non verificata.")
    }.trimEnd()
}

internal fun isEligibleMediaProbe(candidate: MediaCandidate, legacy: List<MediaCandidate>): Boolean =
    candidate in legacy

internal fun mediaProbeReport(results: List<MediaProbeResult>): String =
    if(results.isEmpty()) "" else buildString {
        appendLine()
        appendLine("Test volontari MediaBrowser (snapshot, nessun comando):")
        results.forEach { appendLine(it.export()) }
    }

/** The standard combined action advertises a toggle, not independently tested commands. */
internal fun advertisesTransport(actions:Long?,direct:Long,toggle:Long):Boolean? =
    actions?.let{ (it and (direct or toggle)) != 0L }
