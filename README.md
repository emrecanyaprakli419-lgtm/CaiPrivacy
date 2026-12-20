# Beluga's Patches

**Independent community patch project for Character.AI Android.** Beluga's Patches is not affiliated with, endorsed by, or supported by Character.AI or Morphe.

Beluga's Patches prioritizes privacy first, careful ad/promotion cleanup second, and visual customization third. It is built on the Morphe Patches framework and currently targets the official Android package `ai.character.app`.

## Current development release

**Version:** `v1.0.0-dev.2`  
**Supported app build:** Character.AI `1.17.4` (version code `162`, APKM)

The development bundle contains:

| Patch | Default | Effect |
|---|---:|---|
| Reduce Advertising Identifiers | On | Removes Android advertising ID and Privacy Sandbox advertising permissions. |
| Protect Chat Screens | Off | Optionally applies Android `FLAG_SECURE` to block ordinary screenshots, screen recording and recent-app previews. |

The screenshot-protection patch is opt-in because it can prevent useful screenshots and recordings.

**Important:** Beluga's Patches does not yet remove every in-app ad. The current privacy patch narrows access to advertising identifiers; it does not remove ad SDKs, block ad requests, or guarantee zero telemetry. The exact ad-rendering paths still need to be verified before a safe ad-display patch can be released.

No separate custom-theme, wallpaper, or animation patch has been released yet. The inspected app bundle already contains chat-color and wallpaper handlers; Beluga's Patches will only extend those paths after checking existing permissions and entitlement behavior.

## Install the development bundle

1. Open the [v1.0.0-dev.2 release](https://github.com/emrecanyaprakli419-lgtm/CaiPrivacy/releases/tag/v1.0.0-dev.2).
2. Add this repository as a patch source in Morphe Manager.
3. Enable pre-releases for the source to receive development builds.
4. Apply the patches only to the supported Character.AI `1.17.4` (162) package.

Do not apply this bundle to another app version. Compatibility is intentionally restricted until a new APK build is audited.

## Project roadmap

- **Privacy:** audit SDK initialization and remove only verified, non-essential advertising/measurement access without disrupting login, chat, media, safety or billing.
- **Ads and promotions:** identify actual banner/interstitial UI and distinguish ordinary ads from rewarded ads and subscription flows.
- **Appearance:** explore accent colors, chat surfaces, custom backgrounds, typography and interface density where supported by the app's actual UI.
- **Motion:** evaluate reduced-motion and transition controls while respecting Android accessibility settings.
- **Quality of life:** readability, distraction reduction and sensible performance defaults.

See [FEATURE_PLAN.md](docs/FEATURE_PLAN.md) and [APK_AUDIT_1.17.4.md](docs/APK_AUDIT_1.17.4.md) for implementation details and evidence.

## Important limitations

A Morphe patch changes only code/resources that match a verified fingerprint. Character.AI updates can change classes, methods, resources and UI frameworks, so compatibility must be checked per app version.

Beluga's Patches will not bypass subscriptions, paid features, reward entitlements, rate limits, authentication, age restrictions, safety controls or other access controls. It will not block arbitrary domains or modify private chat contents. SDK code being bundled does not by itself prove that the SDK is initialized or sending data.

The CI build for `v1.0.0-dev.2` succeeded and generated the Morphe bundle. **No on-device functional test has been performed yet.** Treat this as an early development build.

## Build

Use the Morphe patch development environment and run:

```bash
./gradlew buildAndroid
```

The generated bundle is written to `patches/build/libs/`.

## Contributing and reporting

When reporting an issue, include the Character.AI app version and version code, Android version, device architecture, Morphe Manager version, and exact reproduction steps. Remove account identifiers, tokens, private chat contents and other personal data from logs.

## License

See [LICENSE](LICENSE). This repository is an independent patch project.
