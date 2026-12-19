# CaiPrivacy

**Independent community patch project for Character.AI Android.** CaiPrivacy is not affiliated with, endorsed by, or supported by Character.AI or Morphe.

CaiPrivacy's priorities are privacy first, a cleaner interface second, and thoughtful visual customization third. The project is built on the Morphe Patches template and targets the official Android package `ai.character.app`.

## Project goals

- **Privacy controls:** audit app components and SDK initialization, then disable only verified non-essential analytics or tracking paths where safe and technically supported.
- **Ad and promotion cleanup:** identify actual ad placements and promotional UI in each supported app version. Preserve sign-in, chat delivery, media, safety systems, and core service requests.
- **Appearance:** explore configurable accent colors, chat surfaces, backgrounds, typography, and interface density where the app's implementation allows it.
- **Motion:** optional reduced-motion mode and carefully scoped transition/animation adjustments.
- **Quality of life:** readability options, distraction reduction, and sensible performance defaults.

## Important limitations

A patch is not a system-wide firewall. It can only change behavior that is present in the target app and matched by a verified fingerprint. Character.AI updates may change class names, methods, resources, or UI frameworks; compatibility must be checked per app version.

CaiPrivacy will not bypass subscriptions, paid features, rate limits, authentication, or access controls. It will not block arbitrary domains or modify chat contents. No feature is described as working until its implementation has been built and tested against a compatible APK.

## Status

<sub>Early development — no functional Character.AI patches have been released yet.</sub>

See [FEATURE_PLAN.md](docs/FEATURE_PLAN.md) for the implementation plan and [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for patch development details.

## Build

Use the Morphe patch development environment and run:

```bash
./gradlew buildAndroid
```

The generated bundle is written to `patches/build/libs/`.

## Contributing and reporting

When reporting a problem, include:
- Character.AI app version and version code
- Android version and device architecture
- Morphe Manager version
- Exact steps to reproduce
- Relevant logs with account identifiers, tokens, chat contents, and other personal data removed

Do not upload private conversations, authentication tokens, or personal data.

## License

See [LICENSE](LICENSE). Morphe is a separate project; this repository is an independent patch project.
