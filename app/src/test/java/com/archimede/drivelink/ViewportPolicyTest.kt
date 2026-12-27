package com.archimede.drivelink

import org.junit.Assert.*
import org.junit.Test

class ViewportPolicyTest {
    @Test fun nwdFullscreenAndFreeformKeepDock() {
        for (height in listOf(1024f, 816f, 720f)) {
            val p = viewportPolicy(752f,height,1f)
            assertTrue(p.wideBluetooth)
            assertFalse(p.scrollHeader)
            assertFalse(p.scrollDock)
        }
    }
    @Test fun samsungAndNarrowWindowKeepSingleColumn() {
        assertFalse(viewportPolicy(344f,640f,1f).wideBluetooth)
        assertFalse(viewportPolicy(752f,816f,1.5f).wideBluetooth)
        assertEquals(4,dockColumns(338f,1f))
        assertEquals(2,dockColumns(338f,1.5f))
        assertEquals(1,dockColumns(130f,1f))
    }
    @Test fun keyboardAndShortWindowRetainReachableControls() {
        assertTrue(viewportPolicy(352f,300f,1f).scrollHeader)
        assertFalse(viewportPolicy(352f,300f,1f).scrollDock)
        assertTrue(viewportPolicy(352f,180f,1f).scrollDock)
        assertTrue(viewportPolicy(130f,300f,1f).scrollDock)
        assertTrue(compactGtRow(300f,1.5f))
        assertFalse(compactGtRow(300f,1f))
    }
}
