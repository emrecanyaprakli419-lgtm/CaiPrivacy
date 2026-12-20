# Beluga's Patches — Settings Lab

This is a separate Android application used to validate the Beluga's Patches settings UI without modifying or impersonating Character.AI.

## Scope

- Native Kotlin + Jetpack Compose settings screen.
- Local preference persistence across app restarts.
- Demonstration switches for the planned privacy and screen-control sections.
- No Character.AI package, resources, SDKs, login, network calls, or integrity-check interaction.

**Important:** These switches are UI/state-management test controls only. They do not change advertising identifiers, initialize/disable third-party SDKs, or enable screenshot protection. Those integrations require a separately authorized host app or test build.

## Build

From the `test-app` directory, with JDK 17, Gradle 8.13, and Android SDK 36 installed:

```bash
gradle :app:assembleDebug
```

The debug APK is produced at `test-app/app/build/outputs/apk/debug/app-debug.apk`.

This project is intentionally isolated from the Morphe patch build.
