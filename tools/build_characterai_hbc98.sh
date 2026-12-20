#!/usr/bin/env bash
set -euo pipefail

OUT_DIR="${1:-build/characterai-hbc98}"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DIR="$(mkdir -p "$OUT_DIR" && cd "$OUT_DIR" && pwd)"
APK="$OUT_DIR/character-ai-1.17.4.apk"
BUNDLE="$OUT_DIR/index.android.bundle"
WORKSPACE="$OUT_DIR/hbc-workspace"
PATCHED="$OUT_DIR/index.android.bundle.patched"
VERIFY="$OUT_DIR/verify-workspace"
RESOURCE="$ROOT/patches/src/main/resources/caiprivacy/index.android.bundle.gz"

APK_URL='https://apkbog.com/go/?b=aHR0cHM6Ly9mczE2LmFwa2JvZy5jb20vc3RvcmFnZS8yMy8wMDYvODA1LzEwMDY4MDUvQ2hhcmFjdGVyLkFJLTEuMTcuNC5hcGs%2Fcz1aZmpBMnZnY01OazFwUFlnU01LOUdnJmU9MTc5NzgwNzkyOCZsYW5nPWVuJmFwa19pZD0xMTU4MjgzJnByZW1pdW1fc3BlZWQ9MA%3D%3D&file_id=3549464'
EXPECTED_SHA256='305be7f79bc9db9e41a591a8c118f38c04778c105636db45be0321fed2b14d30'

echo "Downloading pinned Character.AI 1.17.4 base APK..."
curl --fail --location --retry 3 --retry-all-errors \
  --user-agent "Mozilla/5.0 (compatible; Beluga's PatchesBuild/1.0)" \
  "$APK_URL" --output "$APK"
echo "$EXPECTED_SHA256  $APK" | sha256sum --check

unzip -p "$APK" assets/index.android.bundle > "$BUNDLE"
python3 - "$BUNDLE" <<'PY'
import pathlib, sys
p = pathlib.Path(sys.argv[1])
b = p.read_bytes()
if len(b) < 12 or int.from_bytes(b[8:12], "little") != 98:
    raise SystemExit("Expected Hermes bytecode version 98.")
print(f"Verified HBC98 input: {len(b):,} bytes.")
PY

rm -rf "$WORKSPACE" "$VERIFY"
talaria disasm "$BUNDLE" "$WORKSPACE"
python3 "$ROOT/tools/patch_characterai_hbc98.py" "$WORKSPACE"
talaria asm "$WORKSPACE" "$PATCHED"

# Re-disassemble the assembled bytecode: this confirms that Talaria can parse
# the modified bundle and that the edited function has valid encoded instructions.
talaria disasm "$PATCHED" "$VERIFY"
python3 - "$VERIFY" <<'PY'
import json, pathlib, sys
p = pathlib.Path(sys.argv[1])
strings = json.loads((p / "strings.json").read_text())
s = next((x["value"] for x in strings if x["id"] == 86597), None)
if s is None or s.rstrip() != "Beluga's Patches":
    raise SystemExit("Round-trip check failed: Beluga's Patches label missing.")
tasm = (p / "functions.tasm").read_text()
start = tasm.find(".function @36433\n")
end = tasm.find(".end function", start)
fn = tasm[start:end]
for token in (
    "\"Beluga's Patches            \"",
    '"ProfileSettings.app-settings"',
    '"ProfileSettings.app-theme"',
    '"ProfileSettings.chat-customization"',
    '"ProfileSettings.accessibility"',
):
    if token not in fn and token != "\"Beluga's Patches\"":
        raise SystemExit(f"Round-trip check failed: missing {token}")
if "\"Beluga's Patches            \"" not in tasm[tasm.find(".function @35590\n"):tasm.find(".end function",tasm.find(".function @35590\n"))]:
    raise SystemExit("Round-trip check failed: ProfileSettings entry label missing.")
print("HBC98 round-trip validation passed.")
PY

mkdir -p "$(dirname "$RESOURCE")"
gzip -9 -n -c "$PATCHED" > "$RESOURCE"
echo "Created Morphe patch resource:"
ls -lh "$RESOURCE" "$PATCHED"
sha256sum "$RESOURCE" "$PATCHED"
