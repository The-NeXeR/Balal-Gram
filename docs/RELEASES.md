# Release Management Policy

BalalGram uses **GitHub Releases** on `The-NeXeR/Balal-Gram` (`origin`) as its official distribution channel. Scheduled upstream synchronization runs **never** automatically publish a release.

## Release Channels

| Channel | Approval Environment | GitHub Flag | Manifest Asset Name | Eligibility |
|---|---|---|---|---|
| `stable` | Protected `production` environment (human approval required) | `prerelease: false` | `update-manifest-stable.json` | Approved `master` commits only |
| `beta` | Protected `beta` environment (maintainer review recommended) | `prerelease: true` | `update-manifest-beta.json` | Explicit beta dispatches; opt-in only inside app |

- Both channels keep `applicationId = com.balalgram.messenger` so compatible upgrades preserve user accounts, chats, database schemas, and settings.
- Stable users (`channel = stable`) never receive beta prereleases unless they explicitly switch channel to Beta in **Settings -> BalalGram Settings -> Updates**.

## Versioning Policy

- Base version lives in [`gradle.properties`](../gradle.properties) (`APP_VERSION_CODE`, `APP_VERSION_NAME`) and can be passed cleanly at release time via `-PAPP_VERSION_CODE=<N> -PAPP_VERSION_NAME=<X.Y.Z>`.
- `TMessagesProj_App/build.gradle` multiplies `APP_VERSION_CODE * 10 + abiVersionCode`:
  - `arm64`: `abiVersionCode = 8` (e.g. `7303` -> `73038`, `7304` -> `73048`)
  - `afat` (universal 4-ABI): `abiVersionCode = 9` (`7303` -> `73039`, `7304` -> `73049`)
- **Rule:** Always increment `APP_VERSION_CODE` strictly monotonically across every release (both stable and beta). Never reuse an existing `versionCode` for a different APK.

## Published Release Assets

Every run of `.github/workflows/release.yml` publishes:
1. Signed `BalalGram-<abi_mode>-release.apk` (real BalalGram release keystore; dummy `release.keystore` is explicitly blocked by both Gradle and `verify_release_apk.py --reject-dummy-cert`).
2. `update-manifest-<channel>.json` (schema v1 with Ed25519 signature).
3. `SHA256SUMS-<channel>.txt`.
4. Structured Release Notes (`RELEASE_NOTES.md`) separating BalalGram changes from Official Telegram Android changes plus SHA-256 checksums and upgrade/migration notes.
