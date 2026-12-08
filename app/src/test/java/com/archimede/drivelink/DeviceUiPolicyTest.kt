package com.archimede.drivelink
import org.junit.Assert.*
import org.junit.Test
class DeviceUiPolicyTest {
 @Test fun labelNeverUsesAddressFallback() {
  assertEquals("Dispositivo Bluetooth", deviceLabel(null))
  assertEquals("Dispositivo Bluetooth", deviceLabel("  "))
  assertEquals("Phone", deviceLabel("Ph\none"))
  assertEquals(100, deviceLabel("a".repeat(200)).length)
 }
 @Test fun classIsNotConnectionState() {
  assertEquals(DeviceIcon.PHONE, deviceIcon(0x200))
  assertEquals(DeviceIcon.AUDIO, deviceIcon(0x400))
  assertEquals(DeviceIcon.OTHER, deviceIcon(null))
 }
 @Test fun reportExcludesLocalDeviceNames() {
  val report = Report("test","test",35,"15","arm64",null,true,true,AdapterState.ENABLED,1,emptyList(),false,listOf(PairedDevice("private-device-name",DeviceIcon.PHONE)))
  assertFalse(report.export().contains("private-device-name"))
  assertTrue(report.export().contains("Associati (stack Android): 1"))
 }
}
