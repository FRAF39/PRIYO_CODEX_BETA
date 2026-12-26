# PRIYO CODEX 0.1-beta.1 — initial source pass

Changed Android launcher label and displayed app version. Routed pinned ARM64/x86_64 rootfs and render bundle to FRAF39/FRAF1. Disabled Linux rootfs Hugging Face mirror selection; legacy mirror constants resolve to GitHub only. Redirected app update metadata and APK URL to the same repository. Preserved original package ID and internal Kotlin namespace to avoid breaking hardcoded integration paths. Preserved pinned SHA-256 checks and GPL license.

Not completed: global developer branding, app icons, telemetry audit, media streaming/storage behavior, all other original remote dependencies, and build validation. The source ZIP has empty Termux submodules; obtain their exact upstream commits before building. The three supplied release URLs and checksums have not been verified. The updater requires an actual PRIYO version.json and matching APK naming before use. No APK is included. Do not deploy this initial pass as finished.

## Second source pass
- Replaced exact visible AntiGem labels in selected Kotlin strings and Android string resources. Internal namespace, protocol identifiers and legal notices retained.
- Redirected selected main repository UI links to FRAF39/FRAF1. Other upstream component URLs remain and require individual review; no substitute URLs invented.
- Replaced inherited version.json changelog and version name.
- Reduced startup inline-media cache trimming target from 256 MiB to 32 MiB. This is not a hard storage limit and does not prevent inline media from being written. Existing ChatAudioPlayer already supports direct HTTP streaming. Full media storage redesign is NOT implemented.
- No telemetry SDK was identified by a basic keyword scan; this is not a complete network audit. Existing third-party provider connections and optional plugins remain.
- Launcher icon, application ID, all translations, updater APK compatibility, and runtime behavior remain unverified.
- Missing Termux submodule source prevents complete build validation. No APK produced.

Third pass: disabled inherited donation prompts and Coil disk cache; redirected contributor/issue links. Inline media cache still writes to disk. No APK build; Termux submodules missing.

Fourth pass: replaced launcher foreground/background and legacy launcher PNGs with a new PRIYO-style P icon. Inline audio/video is no longer written by forDisplay merely to display it. Other storage paths still write media; no global no-storage guarantee. No build or runtime test performed.

## Phase 5 — splash branding and verification
- Replaced the upstream splash wordmark with PRIYO CODEX in both pre-Android 12 and Android 12+ splash layouts.
- Reused the PRIYO launcher foreground for the Android 12+ splash icon; removed the obsolete animated upstream splash icon. This is a static icon, not an animation.
- Reviewed inline-media caching: the prior phase avoids display-only copies for audio/video. Image, upload and operational caches were retained to avoid breaking features; no claim of zero disk usage.
- APK build remains unverified in this environment: Android SDK and populated Termux submodules are not present.


## Phase 6 — remaining-work preparation
- Removed stale upstream beta release metadata from version.json. The PRIYO updater now falls back to the top-level release rather than selecting inherited upstream beta notes.
- Added a manual, read-only debug build workflow. It checks for required Termux sources, builds a debug APK and uploads it as an artifact, without publishing a release or using signing secrets.
- This ZIP still has empty Termux submodules and no recorded gitlink revisions; the workflow will stop until the correct revisions are restored. Do not substitute arbitrary upstream HEAD revisions.
- Existing release workflow, external provider endpoints, internal namespace, licenses and operational media storage remain unchanged. No full network audit, APK build, phone test or storage guarantee was possible. The inherited release workflow still requires review before use in the fork.
