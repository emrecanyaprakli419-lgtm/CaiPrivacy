# CaiPrivacy implementation plan

## Supported target

- Android application ID: `ai.character.app`
- Inspected artifact: Character.AI 1.17.4, version code 162 (APKM).
- Project type: Morphe patch bundle.
- Compatibility policy: exact app-version support; fail closed when fingerprints do not match.

## Phase 0 — reverse-engineering and compatibility baseline

- [x] Inspect the supplied APKM, manifest, DEX classes, resources and embedded SDK declarations.
- [x] Record package, version, version code, minimum SDK and APKM ABI variants.
- [x] Identify app-owned Amplitude Engagement initialization method.
- [x] Identify compiled React Native/Hermes theme and ad-related identifiers.
- [ ] Map exact ad rendering call paths and distinguish ads from first-party promotions.
- [ ] Record signing certificate digest and runtime behavior on a clean install.

**Exit status:** partial. Static baseline exists; runtime tracing and exact ad view call paths remain open.

## Phase 1 — privacy

- [x] Remove Android AD_ID and Privacy Sandbox advertising permissions.
- [x] Add an opt-in early return for the app-owned Amplitude Engagement initializer.
- [x] Keep the separate Amplitude analytics instance explicitly out of scope.
- [x] Keep screenshot protection opt-in because it also blocks legitimate captures.
- [ ] Verify all patches on a device with the exact supported app version.
- [ ] Audit the remaining analytics/consent paths before adding further collection controls.

**Guardrails:** no blanket host blocking, no removal of authentication or service security, and no collection or upload of user data by CaiPrivacy.

## Phase 2 — ads and promotional UI

- [ ] Identify actual ad SDK rendering paths and first-party promotional components separately.
- [ ] Confirm a patch point that suppresses ad presentation without changing chat, account, safety, media or subscription behavior.
- [ ] Add a narrowly scoped patch only after the call path and fingerprint are verified.
- [ ] Document whether the patch hides ad UI, prevents ad loading, or changes measurement; do not conflate these effects.

No ad-card/template suppression is currently implemented. SDK presence and bundle string matches alone are not sufficient evidence for a safe patch point.

## Phase 3 — visual customization

The inspected bundle contains identifiers such as `handleSetChatColors` and `handleSetWallpaper`. These are leads, not proof of a complete or patchable implementation.

- [ ] Map handler → state persistence → rendered component.
- [ ] Prefer native resource/style hooks over brittle Hermes bytecode replacement.
- [ ] Explore accent/surface presets, wallpaper/background options, bubble shape, typography scale, contrast and layout density.
- [ ] Keep animation effects optional and low-cost for lower-memory devices.

No theme, wallpaper or animation patch is currently implemented.

## Phase 3.5 — CaiPrivacy settings entry and control center

- [x] Define the required in-app CaiPrivacy settings experience and implementation gates.
- [x] Confirm that Morphe's generic preference framework does not by itself add a row to Character.AI's own React Native Settings screen.
- [ ] Map the exact Character.AI 1.17.4 Settings navigation component and native/React Native boundary.
- [ ] Identify a stable, version-specific insertion hook; reject brittle Hermes bytecode offset/string replacement.
- [ ] Add a CaiPrivacy entry and dedicated screen with persistent runtime preferences.
- [ ] Connect each appearance control to a verified state handler and renderer.
- [ ] Clearly label build-time patch status separately from runtime toggles.

Design specification: [CAIPRIVACY_SETTINGS_DESIGN.md](CAIPRIVACY_SETTINGS_DESIGN.md).

**Current status:** design and static audit started. No in-app settings screen or runtime preference controls are implemented yet.

## Phase 4 — quality of life

- [ ] Reduced-distraction mode.
- [ ] Readability and contrast presets.
- [ ] Optional haptic and animation reduction.
- [ ] Clear descriptions and reset-to-default behavior.

## Verification matrix

For each patch and supported version:

- exact package, version and version code
- fingerprint match and fail-closed behavior
- build and Android API compatibility checks
- clean install and cold start
- login, chat send/receive and history
- voice/media, notifications and settings as applicable
- feature enabled/disabled regression comparison
- known limitations and tested device/OS recorded

## Current release status

- Latest published development bundle: `v1.0.0-dev.3`.
- CI release workflow completed successfully for commit `9c79591d30a2b170d29c3a7fe3f976512dea9e08`.
- The CI result verifies packaging/compilation, not on-device runtime correctness.
- Runtime tests have not yet been performed.
- Exact compatibility is currently limited to Character.AI 1.17.4 (version code 162).

The supplied APKM was used as a static inspection artifact. Do not include account data or private conversations in future test artifacts.
