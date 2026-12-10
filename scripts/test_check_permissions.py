import unittest
from check_permissions import verify

GOOD = """package: com.archimede.drivelink
uses-permission: name='android.permission.BLUETOOTH'
uses-permission: name='android.permission.BLUETOOTH_CONNECT'
"""
class PermissionTests(unittest.TestCase):
    def test_allowed(self):
        self.assertEqual(len(verify(GOOD)), 2)
    def test_network_fails(self):
        with self.assertRaises(ValueError):
            verify(GOOD + "uses-permission: name='android.permission.INTERNET'\n")
    def test_wrong_package_fails(self):
        with self.assertRaises(ValueError):
            verify(GOOD.replace("com.archimede.drivelink", "com.other.app"))
    def test_missing_permission_fails(self):
        with self.assertRaises(ValueError):
            verify(GOOD.replace("android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH"))
if __name__ == "__main__":
    unittest.main()
