import re
import sys
from pathlib import Path
text = Path(sys.argv[1]).read_text()
allowed = {"android.permission.BLUETOOTH", "android.permission.BLUETOOTH_CONNECT", "com.archimede.drivelink.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"}
actual = set(re.findall(r"uses-permission(?:-sdk-23)?: name='([^']+)'", text))
assert {"android.permission.BLUETOOTH", "android.permission.BLUETOOTH_CONNECT"} <= actual, actual
assert actual <= allowed, actual - allowed
print("Permission allowlist OK:", sorted(actual))
