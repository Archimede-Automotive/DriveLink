package com.archimede.drivelink

import org.junit.Assert.*
import org.junit.Test

class ConnectionEvidenceTest {
    @Test fun associationDoesNotProveConnection() {
        val d = PairedDevice("test",DeviceIcon.AUDIO)
        assertFalse(d.confirmedConnected)
        assertEquals("Associato · connessione non verificata",d.connectionLabel)
    }
    @Test fun positiveProfilesRemainLocal() {
        val d = PairedDevice("test",DeviceIcon.AUDIO,audioOutput=true)
        assertTrue(d.confirmedConnected)
        assertEquals("Connesso · A2DP uscita",d.connectionLabel)
        assertEquals("Connesso · headset locale",d.copy(audioOutput=false,localHeadset=true).connectionLabel)
        assertEquals("Connesso · A2DP / headset locali",d.copy(localHeadset=true).connectionLabel)
    }
    @Test fun exportOnlyAggregateEvidence() {
        val r = Report("test","test",35,"15","arm64",null,true,true,AdapterState.ENABLED,1,emptyList(),false,listOf(PairedDevice("private-device-name",DeviceIcon.AUDIO,true)),1,0)
        val out = r.export()
        assertFalse(out.contains("private-device-name"))
        assertTrue(out.contains("A2DP uscita (osservati): 1"))
        assertTrue(out.contains("Headset locale (osservati): Non verificabile"))
        assertTrue(out.contains("HFP Client / PBAP Client: non verificati"))
    }
}
