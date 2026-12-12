import json
from pathlib import Path

registry_path = Path("config/versions.json")
data = json.loads(registry_path.read_text(encoding="utf-8"))

required = [
    "1.8.9", "1.12.2", "1.16.5", "1.18.2", "1.19.4",
    "1.20.1", "1.20.4", "1.21", "1.21.1", "1.21.4",
    "1.21.5", "1.21.8", "1.21.10", "1.21.11"
]

entries = data.get("versions", [])
ids = [entry.get("id") for entry in entries]

if len(ids) != len(set(ids)):
    raise SystemExit("ERROR: duplicate Minecraft version IDs found")

missing = sorted(set(required) - set(ids))
if missing:
    raise SystemExit(f"ERROR: missing required versions: {', '.join(missing)}")

allowed_statuses = {"planned", "experimental", "stable"}
for entry in entries:
    if entry.get("status") not in allowed_statuses:
        raise SystemExit(f"ERROR: invalid status for {entry.get('id')}")
    if not isinstance(entry.get("java"), int):
        raise SystemExit(f"ERROR: missing Java version for {entry.get('id')}")

print(f"ASTRA version registry OK: {len(entries)} Minecraft versions listed.")
print("Registry validation does not imply that any game version is implemented or supported.")
