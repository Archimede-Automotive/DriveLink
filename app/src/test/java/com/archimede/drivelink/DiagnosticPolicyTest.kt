package com.archimede.drivelink

import org.junit.Assert.*
import org.junit.Test

class DiagnosticPolicyTest {
 @Test fun noAdapter() = assertEquals(AdapterState.ABSENT, adapterState(false, false, null))
 @Test fun missingPermission() = assertEquals(AdapterState.PERMISSION_REQUIRED, adapterState(true, false, true))
 @Test fun unknownNotOff() = assertEquals(AdapterState.UNKNOWN, adapterState(true, true, null))
 @Test fun enabled() = assertEquals(AdapterState.ENABLED, adapterState(true, true, true))
 @Test fun disabled() = assertEquals(AdapterState.DISABLED, adapterState(true, true, false))
 @Test fun zeroOnlyWhenObserved() {
  assertEquals("0", pairedLabel(AdapterState.ENABLED, 0))
  assertEquals("Non verificabile", pairedLabel(AdapterState.ENABLED, null))
  assertEquals("Non verificabile", pairedLabel(AdapterState.DISABLED, 0))
 }
 @Test fun distinctAndOrdered() {
  val a = MediaCandidate("a", "Service")
  val b = MediaCandidate("b", "Service")
  assertEquals(listOf(a,b), distinctCandidates(listOf(b,a,b)))
 }
}
