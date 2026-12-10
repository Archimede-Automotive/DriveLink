package com.archimede.drivelink

import org.junit.Assert.*
import org.junit.Test

class MediaProbePolicyTest {
    private val candidate = MediaCandidate("test.pkg","test.Service")
    @Test fun onlyLegacyCandidatesEligible() {
        assertTrue(isEligibleMediaProbe(candidate,listOf(candidate)))
        assertFalse(isEligibleMediaProbe(candidate,emptyList()))
        assertFalse(isEligibleMediaProbe(candidate,listOf(candidate.copy(className="Other"))))
    }
    @Test fun reportDistinguishesFalseUnknownAndFailure() {
        val result = MediaProbeResult(candidate,MediaProbeStatus.ACCESSIBLE,true,false,true,null,false,null)
        assertTrue(result.export().contains("Metadati presenti: sì"))
        assertTrue(result.export().contains("stato playback presente: no"))
        assertTrue(result.export().contains("pause=non verificabile"))
        assertTrue(result.export().contains("nessun comando provato"))
        val failed = result.copy(status=MediaProbeStatus.REJECTED)
        assertFalse(failed.export().contains("Azioni dichiarate"))
        assertTrue(failed.export().contains("rifiutata"))
    }
    @Test fun combinedPlayPauseIsRecognizedWithoutInventingCommands(){
        assertEquals(true,advertisesTransport(4L,1L,4L))
        assertEquals(true,advertisesTransport(1L,1L,4L))
        assertEquals(false,advertisesTransport(2L,1L,4L))
        assertNull(advertisesTransport(null,1L,4L))
    }
    @Test fun reportIsOptIn() {
        assertEquals("",mediaProbeReport(emptyList()))
        assertTrue(mediaProbeReport(listOf(MediaProbeResult(candidate,MediaProbeStatus.TIMEOUT))).contains("snapshot"))
    }
}
