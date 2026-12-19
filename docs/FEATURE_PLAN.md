# CaiPrivacy implementation plan

## Supported target

- Android application ID: `ai.character.app`
- Project type: Morphe patch bundle
- Compatibility policy: explicit app-version support; fail closed when fingerprints do not match.

## Phase 0 — reverse-engineering and compatibility baseline

- Record the exact APK version, version code, min/target SDK, ABI, and signing certificate digest.
- Inspect the manifest, DEX classes, resources, and embedded SDK declarations.
- Map the app's UI framework and identify the actual ad placements, promotion surfaces, analytics SDKs, and startup providers.
- Build a fingerprint inventory with confidence and version coverage.
- Keep chat, authentication, safety, media, and subscription state flows out of scope.

**Exit criteria:** a reproducible APK baseline and evidence-backed fingerprints. No guessed package/class names.

## Phase 1 — privacy

1. Inventory SDK initialization and data collection surfaces.
2. Separate essential service traffic from optional analytics/advertising traffic.
3. Add narrowly scoped, version-gated controls for verified non-essential behavior.
4. Preserve crash diagnostics only where clearly disclosed and user-controllable.
5. Add a compatibility-safe default and document every changed code path.

**Guardrails:** no blanket host blocking, no removal of authentication or service security, no collection or upload of user data by CaiPrivacy.

## Phase 2 — ads and promotional UI

- Identify ad SDK rendering paths and in-app promotional components independently.
- Remove or suppress only the ad/promotion view path after confirming it is distinct from chat and account functionality.
- Do not spoof subscription entitlements, bypass paid features, or interfere with ad-reward/accounting APIs.
- Provide a clear compatibility note for each supported version.

## Phase 3 — visual customization

Explore only features supported by the app's real UI framework:
- accent and surface color presets
- custom chat background or wallpaper, if the view uses a patchable resource/component
- message bubble shape and spacing
- typography scale and contrast
- compact/comfortable layout density
- reduced motion and selective transition tuning

Prefer native resource/style hooks over brittle runtime view traversal. Avoid heavy blur, continuous animation, and expensive image effects on low-memory devices.

## Phase 4 — quality of life

- reduced-distraction mode
- improved contrast/readability presets
- optional haptic and animation reduction
- clear settings descriptions and reset-to-default behavior

## Verification matrix

For every patch:
- exact Character.AI version and version code
- fingerprint match count and failure behavior
- build and Android API compatibility checks
- cold start, login, chat send/receive, chat history, voice/media, and settings smoke tests as applicable
- regression test with feature enabled and disabled
- document known limitations

## Current status

Planning and repository setup only. Functional patch code has not yet been added or tested. The next required input for implementation is a legally obtained APK of the exact Character.AI version to inspect, or a reproducible DEX/resource dump from that version. Never include account data or private conversations in that artifact.
