#!/usr/bin/env python3
"""Apply the version-pinned Beluga's Patches hub integration to Character.AI HBC 98.

The patch deliberately reuses existing Settings route descriptors and existing
navigation destinations. It fails closed when the expected bundle/function
layout differs from the audited Character.AI 1.17.4 build.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path

TARGET_FUNCTION = 36433
TARGET_STRING = 86597
EXPECTED_STRING = "ProfileSettings.data-privacy"

# Existing object-literal descriptors from ProfileSettingsScreen:
#   12575 / 1660957 -> AppThemeSettings
#   12576 / 1630631 -> ChatCustomizationSettings
#   12573 / 1660963 -> AccessibilitySettings
# These route names and buffers are taken from the audited 1.17.4 bundle.
APP_SETTINGS_SECTION = """    GetByIdShort r13, r17, cache:27, s@159 "jsxs"
    GetByIndex r11, r15, 8
    Call2 r11, r16, r1, r11
    GetById r12, r11, cache:34, s@34618 "SettingSection"
    NewObjectWithBufferLong r11, 12571, 226177
    LoadConstStringLongIndex r14, s@83450 "ProfileSettings.app-settings"
    Call2 r19, r20, r1, r14
    GetByIdShort r14, r19, cache:31, s@39 "toString"
    Call1 r14, r14, r19
    PutOwnBySlotIdx r11, r14, 0

    GetByIdShort r21, r17, cache:29, s@158 "jsx"
    GetByIndex r14, r15, 8
    Call2 r14, r16, r1, r14
    GetById r19, r14, cache:35, s@20536 "SettingItem"
    NewArray r14, 3

    NewObjectWithBufferLong r22, 12575, 1660957
    LoadConstStringLongIndex r23, s@83452 "ProfileSettings.app-theme"
    Call2 r24, r20, r1, r23
    GetByIdShort r23, r24, cache:31, s@39 "toString"
    Call1 r23, r23, r24
    PutOwnBySlotIdx r22, r23, 2
    Call3 r22, r21, r1, r19, r22
    DefineOwnInDenseArray r14, r22, 0

    NewObjectWithBufferLong r22, 12576, 1630631
    LoadConstStringLongIndex r23, s@85493 "ProfileSettings.chat-customization"
    Call2 r24, r20, r1, r23
    GetByIdShort r23, r24, cache:31, s@39 "toString"
    Call1 r23, r23, r24
    PutOwnBySlotIdx r22, r23, 2
    Call3 r22, r21, r1, r19, r22
    DefineOwnInDenseArray r14, r22, 1

    NewObjectWithBufferLong r22, 12573, 1660963
    LoadConstStringLongIndex r23, s@82602 "ProfileSettings.accessibility"
    Call2 r24, r20, r1, r23
    GetByIdShort r23, r24, cache:31, s@39 "toString"
    Call1 r23, r23, r24
    PutOwnBySlotIdx r22, r23, 2
    Call3 r22, r21, r1, r19, r22
    DefineOwnInDenseArray r14, r22, 2

    PutOwnBySlotIdx r11, r14, 1
    Call3 r11, r13, r1, r12, r11
"""

def patch_workspace(workspace: Path) -> None:
    strings_path = workspace / "strings.json"
    functions_path = workspace / "functions.tasm"
    bundle_path = workspace / "bundle.json"

    strings = json.loads(strings_path.read_text(encoding="utf-8"))
    bundle = json.loads(bundle_path.read_text(encoding="utf-8"))
    if bundle.get("header", {}).get("version") != 98:
        raise SystemExit("Refusing to patch: expected Hermes HBC 98.")
    if bundle.get("header", {}).get("functionCount") != 82683:
        raise SystemExit("Refusing to patch: unexpected function table size.")

    target = [item for item in strings if item.get("id") == TARGET_STRING]
    if len(target) != 1 or target[0].get("value") not in (
        EXPECTED_STRING,
        "Beluga's Patches            ",
    ):
        raise SystemExit(
            "Refusing to patch: string 86597 no longer matches the audited "
            "ProfileSettings.data-privacy entry."
        )
    target[0]["value"] = "Beluga's Patches            "

    source = functions_path.read_text(encoding="utf-8")
    old_key_reference = 's@86597 "ProfileSettings.data-privacy"'
    if source.count(old_key_reference) != 2:
        raise SystemExit("Refusing to patch: expected the Settings row and screen title to share string 86597.")
    # Keep the inline TASM string operands in sync with strings.json. Talaria
    # treats those inline values as authoritative when rebuilding the bundle.
    source = source.replace(old_key_reference, "s@86597 \"Beluga's Patches            \"")
    begin = source.find(f".function @{TARGET_FUNCTION}\n")
    if begin < 0:
        raise SystemExit("Refusing to patch: DataPrivacyScreen function was not found.")
    end = source.find(".end function", begin)
    if end < 0:
        raise SystemExit("Refusing to patch: malformed DataPrivacyScreen function.")
    end += len(".end function")
    fn = source[begin:end]

    if '"ProfileSettings.app-settings"' in fn:
        raise SystemExit("Beluga's Patches hub section is already present; refusing duplicate patch.")
    marker = (
        "    NewArray r10, 2\n"
        "    DefineOwnInDenseArray r10, r11, 0\n"
    )
    if fn.count(marker) != 1:
        raise SystemExit("Refusing to patch: expected DataPrivacyScreen section boundary changed.")

    insertion = fn.index(marker) + len(marker)
    legal_section_end = "    DefineOwnInDenseArray r10, r11, 1\n"
    ending = fn.find(legal_section_end, insertion)
    if ending < 0 or fn.count(legal_section_end) != 1:
        raise SystemExit("Refusing to patch: expected second Settings section boundary changed.")

    # Replace the old legal-link section with the Beluga's Patches quick-control section.
    # The account-level legal/privacy destinations remain available elsewhere in the app.
    patched_fn = fn[:insertion] + APP_SETTINGS_SECTION + fn[ending:]
    new_source = source[:begin] + patched_fn + source[end:]

    # Ensure the function still retains the original registered route and the new
    # destinations are exactly the audited app-owned settings screens.
    for required in (
        'LoadConstStringLongIndex r3, s@77057 "DataPrivacy"',
        '"ProfileSettings.app-settings"',
        '"ProfileSettings.app-theme"',
        '"ProfileSettings.chat-customization"',
        '"ProfileSettings.accessibility"',
    ):
        if required not in patched_fn:
            raise SystemExit(f"Refusing to patch: required invariant missing: {required}")

    strings_path.write_text(
        json.dumps(strings, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    functions_path.write_text(new_source, encoding="utf-8")
    print(
        "Patched HBC 98 workspace: Beluga's Patches label + existing app-owned "
        "theme/chat/accessibility settings."
    )

def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("workspace", type=Path)
    args = parser.parse_args()
    if not args.workspace.is_dir():
        raise SystemExit(f"Workspace does not exist: {args.workspace}")
    patch_workspace(args.workspace)

if __name__ == "__main__":
    main()
