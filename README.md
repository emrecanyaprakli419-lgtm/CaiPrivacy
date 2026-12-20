# Beluga's Patches

Privacy-focused modifications for Character.AI on Android, distributed as a Morphe-compatible patch bundle.

Beluga's Patches is an independent community project. It is not affiliated with, endorsed by, or supported by Character.AI or Morphe.

## Overview

The current compatibility baseline is Character.AI for Android, package `ai.character.app`, version **1.17.4 (version code 162)**. Patch compatibility is version-specific and is not assumed across app updates.

The project focuses on narrowly scoped privacy controls and a native-feeling entry point for existing app settings.

## Patch catalogue

| Patch | Purpose | Default |
|---|---|---:|
| **Beluga's Patches** | Adds a branded entry to Character.AI Settings and links to the app's existing privacy, appearance and accessibility screens. | Enabled |
| **Reduce Advertising Identifiers** | Removes the Android advertising ID and Privacy Sandbox advertising permissions from the supported target. | Enabled |
| **Disable Amplitude Engagement** | Optionally skips the app-owned Amplitude Engagement initializer. The separate Amplitude analytics instance is not modified. | Disabled |
| **Protect Chat Screens** | Optionally applies Android `FLAG_SECURE` to restrict ordinary screenshots, screen recording and recent-app previews. | Disabled |

The generated [patch catalogue](PATCHES.md) is maintained by the release workflow.

## Technical profile

- **Platform:** Android
- **Target application:** Character.AI (`ai.character.app`)
- **Compatibility baseline:** 1.17.4 / version code 162
- **Patch format:** Morphe `.mpp`
- **Application bundle:** React Native with Hermes bytecode (HBC98)
- **Implementation:** Kotlin patch definitions and version-pinned bundle transformation
- **Build:** Gradle; CI validates bytecode transformation, packaging and Android API compatibility

## Scope and limitations

- Advertising identifier permission reduction is not a complete ad blocker and does not remove every advertising or analytics SDK.
- The Amplitude Engagement patch is separate from the app's other analytics components.
- Screenshot protection may also prevent legitimate screenshots and recordings.
- Appearance and accessibility shortcuts open controls already provided by Character.AI; they are not independent theme or typography engines implemented by this project.
- Build-time patch options require a rebuilt patch bundle; they are not automatically runtime switches.
- Support is currently limited to the exact version listed above. Other versions require inspection and compatibility validation.
- Successful CI builds verify the build pipeline, not real-device behavior. Device-level smoke testing must be completed before claiming runtime validation.

## Build

Build the Morphe patch bundle:

```bash
./gradlew :patches:buildAndroid
```

The generated `.mpp` file is placed in `patches/build/libs/`. A patch bundle is not a replacement APK/APKM: Morphe applies it to a compatible base application.

## Development and verification

Development work is maintained on the `dev` branch. The `main` branch is the stable project-facing branch.

Before a release is considered production-ready, the target fingerprint, bytecode round-trip, package contents and Android API compatibility must pass CI. A clean-install device test should then verify launch, authentication, chat, settings and relevant enabled/disabled patch behavior.

See:
- [Implementation plan](docs/FEATURE_PLAN.md)
- [Character.AI 1.17.4 static audit](docs/APK_AUDIT_1.17.4.md)
- [Settings integration design](docs/CAIPRIVACY_SETTINGS_DESIGN.md)
- [Changelog](CHANGELOG.md)

## Security and privacy

The project does not bypass subscriptions, paid features, authentication, rate limits, age restrictions, safety controls or other access controls. Beluga's Patches does not collect or upload user data.

Static SDK presence is not treated as proof of runtime initialization or network transmission. Findings and feature claims are limited to evidence available from inspection and testing.

When reporting an issue, include the target app version, Android version, device architecture, Morphe version and reproducible steps. Remove account identifiers, access tokens and private conversation content from logs.

## Licensing

Licensed under [GNU General Public License v3.0](LICENSE). Morphe compatibility is descriptive only; this project uses distinct branding and is independently maintained.
