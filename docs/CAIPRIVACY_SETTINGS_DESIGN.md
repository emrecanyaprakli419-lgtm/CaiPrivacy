# Beluga's Patches in-app settings design

## Goal

Add a `Beluga's Patches` entry to Character.AI's own Settings screen. Selecting it must open a dedicated settings surface inside the app, not merely the Morphe Manager patch-selection screen.

Target baseline: Character.AI 1.17.4 (version code 162), package `ai.character.app`.

## Required user experience

### Entry point

- A visible row named **Beluga's Patches** in the app's existing Settings screen.
- A shield/settings icon consistent with the host app.
- Selecting the row opens the Beluga's Patches control center.
- Back navigation returns to the original Settings screen.
- The feature must not replace or break existing settings rows.

### Control center sections

#### Privacy

- Advertising identifier reduction: build-time status, read-only after installation.
- Amplitude Engagement: build-time status, read-only after installation.
- Screenshot protection: build-time status, read-only after installation.
- Future runtime privacy controls only after their exact app-owned call paths are audited.

#### Appearance

- Theme preset and accent color.
- Chat wallpaper/background.
- Chat color/bubble preset.
- Animation reduction.
- Text scale/readability.

Each runtime control must be connected to a verified renderer/state handler and persist its value across process restarts. A control must not be displayed as functional until its behavior is implemented.

#### About and reset

- Beluga's Patches version and supported host-app version.
- Reset Beluga's Patches runtime preferences.
- Explain which settings require rebuilding/repatching the APK.

## Technical findings

- The inspected APK is React Native with a compiled Hermes bundle and contains native Android code.
- The Hermes bundle contains identifiers such as `handleSetChatColors` and `handleSetWallpaper`. These are leads only; they do not prove the complete state flow or a safe hook.
- Morphe's shared settings framework can add preference screens to Morphe-integrated applications. That mechanism alone does not automatically add a row to Character.AI's own React Native Settings screen.
- The Beluga's Patches project is a Morphe patch bundle. The current implementation adds a Settings entry by transforming the version-pinned HBC98 React Native bundle and reuses the registered DataPrivacy route as its control center. It does not add a separate runtime preference bridge.

## Implementation sequence

1. Identify the actual Character.AI Settings navigation component and the native/React Native boundary from the exact 1.17.4 bundle.
2. Identify a stable, version-specific hook that can add a Beluga's Patches row without rewriting arbitrary Hermes bytecode.
3. Add a native Beluga's Patches screen/bridge with a small, versioned preference store.
4. Wire the row to the screen and verify back navigation, process recreation and preference persistence.
5. Map each appearance setting from UI control to state persistence and renderer before enabling it.
6. Add runtime privacy switches only where the app exposes a safe runtime control. Keep build-time manifest/DEX patches clearly marked as build-time.
7. Add compatibility fingerprints and fail closed for any unrecognized app version.

## Safety and reliability requirements

- No blanket network blocking or broad SDK removal.
- Do not alter authentication, chat transport, moderation/safety, media, voice, subscriptions or billing.
- No fake toggles: every visible switch must change a verified behavior.
- Keep unknown or unsupported app versions unsupported.
- Test cold start, warm navigation, process recreation, login, chat, history, voice/media, and original settings navigation.
- Do not claim device validation until tested on a real installation.

## Additional static inspection findings

The supplied `assets/index.android.bundle` contains React Native/Hermes code and localization keys for the app's settings surfaces, including:

- `ProfileSettings.screens.data-privacy`
- `ProfileSettings.screens.app-theme`
- `ProfileSettings.screens.accessibility`
- `ProfileSettings.screens.chat-customization`
- `ProfileSettingsV2`

This confirms that the relevant settings UI is implemented in the React Native application layer, not as a conventional Android `PreferenceScreen` XML resource. The Morphe `settingsPatch` helper adds preferences to Morphe's own preference screen; it does not automatically insert a row into this React Native settings navigation.

The bundle contains compiled Hermes bytecode. The strings above are localization/navigation identifiers, not a verified patch point. Replacing a string or editing an arbitrary byte offset would not reliably create a working screen or navigation action.

The supplied bundle header identifies **Hermes bytecode version 98 (HBC 98)**. This matters because a working integration requires a version-98-aware disassembler/assembler and a verified function-level change, followed by a round-trip and runtime launch test. A string-table match alone cannot establish the navigation callback or safely add a route. The current project includes a Hermes HBC98 transformation pipeline using Talaria. The transformation is round-trip validated in CI; this is still not a substitute for an on-device smoke test.


## Current status

**Implementation now exists on `dev`, pending CI and device verification.**

The implementation reuses the existing `DataPrivacy` navigation route and renames its Settings entry and NavBar title to `Beluga's Patches`. The data-privacy controls remain in place. The former legal-links section is replaced by an App settings section with links to the existing `AppThemeSettings`, `ChatCustomizationSettings`, and `AccessibilitySettings` routes. These are the host application's existing screens and persistence handlers; no fake Beluga's Patches switches are added. The patch is pinned to HBC98 and Character.AI 1.17.4. CI must validate assembly and the MPP payload; the app has not yet been smoke-tested on a physical device.
