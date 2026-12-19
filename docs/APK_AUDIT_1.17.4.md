# Character.AI 1.17.4 APK audit

## Artifact identity

| Field | Observed value |
|---|---|
| App | Character AI: Chat, Talk, Text |
| Package | `ai.character.app` |
| Version | `1.17.4` |
| Version code | `162` |
| APKM architecture variants | ARM64, ARMv7, x86, x86_64 |
| Minimum SDK | 24 |
| Target SDK | 36 |
| Uploaded artifact SHA-256 | `a01dfde8a4479eaf3e7e0337bba1e985ac1856fe1c0eeb62f21dfcf9b31ccf78` |

This audit describes the supplied APKM artifact only. It is not a runtime network-traffic audit.

## Manifest observations

The base manifest requests:

- `com.google.android.gms.permission.AD_ID`
- `android.permission.ACCESS_ADSERVICES_TOPICS`
- `android.permission.ACCESS_ADSERVICES_ATTRIBUTION`
- `android.permission.ACCESS_ADSERVICES_AD_ID`

It also contains the normal app permissions for internet access, network state, voice input, notifications, media, camera and billing. CaiPrivacy's first patch intentionally leaves those untouched.

Google Analytics default consent metadata is present with the following values set to `false` in the inspected manifest:

- `google_analytics_default_allow_analytics_storage`
- `google_analytics_default_allow_ad_storage`
- `google_analytics_default_allow_ad_user_data`
- `google_analytics_default_allow_ad_personalization_signals`

These values are only the packaged defaults observed in this artifact. Additional metadata is also present: `firebase_analytics_collection_enabled=false`, `firebase_analytics_collection_deactivated=false`, `google_analytics_adid_collection_enabled=true`, `google_analytics_ssaid_collection_enabled=true`, `google_analytics_automatic_screen_reporting_enabled=true`, `app_data_collection_default_enabled=true`, and `io.sentry.auto-init=false`. The mixed settings mean the manifest alone cannot establish which collection paths are active at runtime or whether the app changes them after startup.

## Bundled SDK evidence

The DEX and manifest include code/components associated with multiple advertising and measurement SDK families, including Google Mobile Ads, Meta/Facebook Audience Network, AppLovin, InMobi, Yandex, Vungle, ByteDance/Pangle, Mintegral/MBridge, Unity Ads, AppMetrica, AppsFlyer, Amplitude, Braze and Sentry.

SDK code being bundled or a component being declared is not sufficient evidence that the app initializes it, makes a network request, or displays an ad in a specific screen. Runtime tracing and call-path verification are still required before disabling any SDK or UI component.

The app also exposes native privacy bridge modules for several ad networks (for example, AppLovin, InMobi, Meta, Mintegral, Moloco, Pangle, Vungle and Yandex). This is an indication that privacy/consent integration exists; it is not a substitute for validating how each bridge is used by the JavaScript bundle.

## UI and theme observations

The compiled React Native/Hermes bundle contains identifiers including `handleSetChatColors` and `handleSetWallpaper`, as well as ad-related identifiers such as `initializeInterstitialAds` and `BannerAdTypes`.

This indicates that chat color and wallpaper handlers exist in the bundled application code. It does not establish their full implementation or the safest patch points. The first theme patch should be built only after the relevant handler, state persistence path and rendered component are mapped.

## Implemented patch

### Reduce Advertising Identifiers

The first patch removes only these manifest permissions:

- `com.google.android.gms.permission.AD_ID`
- `android.permission.ACCESS_ADSERVICES_TOPICS`
- `android.permission.ACCESS_ADSERVICES_ATTRIBUTION`
- `android.permission.ACCESS_ADSERVICES_AD_ID`

It does not remove ad SDK classes, ad activities, analytics SDKs, network access, account flows, chat, safety, subscriptions or billing. It reduces access to advertising identifiers/measurement APIs; it is not a complete ad blocker or a no-telemetry guarantee.

### Amplitude Engagement patch

An opt-in patch is present for `MainApplication.initializeAmplitudeEngagement(Context, String): boolean`. Static DEX inspection confirms that this method has two local registers, so the early `false` return does not overwrite either input parameter. The patch is disabled by default and does not claim to disable the separate Amplitude analytics instance. It still requires a successful Morphe build and runtime smoke test.

## Not yet verified

- No on-device test has been run.
- Ad rendering locations and the active SDK mediation path have not yet been confirmed by runtime tracing.
- No Hermes bytecode has been rewritten.
- Theme, wallpaper and animation modifications have not yet been implemented.
- The `v1.0.0-dev.3` release workflow completed successfully and published a 39,033-byte `.mpp` bundle. This verifies the CI build/package path for the included patch set, but not installation or runtime behavior on a device.


## Release verification update

- Published development release: `v1.0.0-dev.3`.
- CI workflow: completed successfully for commit `9c79591d30a2b170d29c3a7fe3f976512dea9e08`.
- Published asset: `patches-1.0.0-dev.3.mpp`.
- Runtime installation and behavior remain unverified.
