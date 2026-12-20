# Beluga's Patches

**Beluga's Patches** is an independent, privacy-focused Morphe patch project for the Character.AI Android app. It aims to reduce unnecessary advertising/measurement exposure and provide a carefully integrated in-app place for privacy and appearance-related controls.

This is a community project. It is not affiliated with, endorsed by, or supported by Character.AI or Morphe.

## What this project does

The current development target is the official Android package `ai.character.app`, specifically Character.AI **1.17.4 (version code 162)**.

The `dev` branch currently contains these patch areas:

- **Advertising identifier reduction:** removes Android advertising ID and Privacy Sandbox advertising permissions from the patched app.
- **Amplitude Engagement control:** an opt-in build-time patch that skips the app-owned Amplitude Engagement initializer. The separate Amplitude analytics instance is not covered.
- **Screenshot protection:** an optional Android `FLAG_SECURE` patch to block ordinary screenshots, screen recording and recent-app previews. This can also block legitimate captures.
- **Beluga's Patches in-app entry:** adds a Beluga's Patches row to Character.AI Settings and reuses the app's existing Data Privacy screen as its control center.
- **Appearance and accessibility shortcuts:** the control center links to the host app's existing theme, chat-customization and accessibility screens. These are existing Character.AI controls; they are not newly implemented Beluga's Patches toggles.

## Important limitations

- This project does **not** currently guarantee removal of every in-app advertisement.
- It does not blanket-block network domains or remove all analytics SDKs.
- Appearance shortcuts open existing Character.AI settings. New independent theme, wallpaper, animation or typography controls have not yet been implemented.
- Build-time patches are not runtime switches. A setting that requires rebuilding/repatching is documented as such.
- Compatibility is intentionally restricted to Character.AI 1.17.4 (162) until another app version is inspected and validated.
- CI checks establish build/packaging integrity, not successful operation on a physical device. Do not treat the project as device-tested until a real installation has been smoke-tested.

## Why the Morphe .mpp is much smaller than the original app

A Morphe `.mpp` is a **patch bundle**, not a replacement Character.AI APK/APKM. The original app remains the installation base. The patch package contains patch definitions and only the resources needed to modify the target app. Therefore, a 13 MB patch bundle can be valid even when the original APKM is around 190 MB.

The size difference alone does not prove that the patch is complete. The build workflow checks that the compressed Hermes HBC98 bundle is embedded and valid, and compiles the patch module. The actual patch still needs to be applied to the exact supported app version and tested on-device.

## Build and compatibility

- Patch framework: Morphe Patches
- Android application ID: `ai.character.app`
- Supported baseline: Character.AI 1.17.4, version code 162
- React Native JavaScript bundle: Hermes bytecode version 98 (HBC98)

The HBC98 transformation is version-pinned. The build script disassembles, patches, reassembles and round-trip validates the bundle before it is packaged into the Morphe patch.

Build locally with:

```bash
./gradlew :patches:buildAndroid
```

Generated Morphe bundles are written to `patches/build/libs/`.

## Project roadmap

1. **Privacy validation:** verify each patch on a clean install and audit remaining consent/measurement paths without breaking login, chat, media, safety or billing.
2. **Advertising UI:** identify real ad-rendering paths and distinguish ads from first-party promotions before implementing narrowly scoped suppression.
3. **Appearance:** map existing settings handlers and persistence before adding any new controls.
4. **Quality of life:** consider reduced motion, readability and contrast improvements with accessibility and low-end device performance in mind.

See [FEATURE_PLAN.md](docs/FEATURE_PLAN.md) and [CAIPRIVACY_SETTINGS_DESIGN.md](docs/CAIPRIVACY_SETTINGS_DESIGN.md) for technical details.

## Security and privacy boundaries

Beluga's Patches does not bypass subscriptions, paid features, reward entitlements, rate limits, authentication, age restrictions, safety controls or other access controls. It does not collect or upload user data. SDK code being present in an app does not, by itself, prove that the SDK is initialized or transmitting data.

When reporting issues, include the app version, Android version, device architecture, Morphe Manager version and reproduction steps. Remove account identifiers, tokens and private chat contents from logs.

## License

See [LICENSE](LICENSE). This is an independent community patch project.
