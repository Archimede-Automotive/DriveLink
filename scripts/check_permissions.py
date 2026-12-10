"""Fail closed on unexpected APK permissions (aapt dump permissions)."""
import re
import sys
from pathlib import Path

ALLOWED = {
    "android.permission.BLUETOOTH",
    "android.permission.BLUETOOTH_CONNECT",
    "com.archimede.drivelink.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
}
REQUIRED = {"android.permission.BLUETOOTH", "android.permission.BLUETOOTH_CONNECT"}

def verify(text):
    package = re.search(r"^package:\s*(?:name=)?['\"]?([^'\"\s]+)", text, re.M)
    if not package or package.group(1) != "com.archimede.drivelink":
        raise ValueError("Unexpected or missing APK package")
    actual = set(re.findall(r"uses-permission(?:-sdk-23)?: name='([^']+)'", text))
    if not REQUIRED <= actual:
        raise ValueError(f"Missing permissions: {sorted(REQUIRED - actual)}")
    if not actual <= ALLOWED:
        raise ValueError(f"Unexpected permissions: {sorted(actual - ALLOWED)}")
    return actual

if __name__ == "__main__":
    try:
        actual = verify(Path(sys.argv[1]).read_text())
    except (ValueError, OSError, IndexError) as error:
        sys.exit(f"Permission verification failed: {error}")
    print("Permission allowlist OK:", sorted(actual))
