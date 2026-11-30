# In-App Update System Architecture

The BalalGram in-app updater checks **only BalalGram's own GitHub Releases** (`The-NeXeR/Balal-Gram`), completely separated from official Telegram upstream and `DrKLO` / third-party builds.

## Package Structure (`org.telegram.messenger.balalgram.updates`)

- `UpdateManager` — singleton coordinator, concurrent check/download deduplication, staged APK recovery after process death, `JobScheduler` management.
- `GitHubReleaseProvider` — HTTPS client querying `/repos/<owner>/<repo>/releases?per_page=15` with ETag (`If-None-Match`), rate-limit backoff (`X-RateLimit-Reset`), 5-hop HTTPS redirect validation, and typed error mapping.
- `UpdateManifest` & `UpdateManifestParser` — immutable schema v1 model and strict JSON/URL validator (`github.com` / `*.githubusercontent.com` HTTPS hosts only).
- `Ed25519Verifier` — pure Java 8 RFC 8032 Ed25519 verifier supporting key rotation (`key_id -> public_key`).
- `UpdateChecker` — evaluates channel, package ID, `withdrawn` / `expires_at`, `min_supported_version_code`, ABI match (`Build.SUPPORTED_ABIS`), `min_android_sdk`, live signing cert match, and strictly higher `versionCode`.
- `UpdateDownloader` — downloads into `files/cache/balal_updates/*.apk.part` (exposed via `@xml/provider_paths`), enforces `StatFs` storage headroom (`size + 16 MB`), streams SHA-256 verification, supports cancel/retry, and deletes corrupted partials.
- `UpdateVerifier` — verifies APK file size, SHA-256, ZIP/`AndroidManifest.xml`, `PackageManager.getPackageArchiveInfo(...)` package ID, exact `versionCode`, downgrade prevention, SDK compatibility, signing certificate match against both the manifest and live installed app, and manifest Ed25519 signature.
- `UpdateInstaller` — checks `canRequestPackageInstalls()` on API 26+, mints `FileProvider` content URI (`${applicationId}.provider`), and launches Android's supported package installer UI cleanly.
- `UpdateNotificationManager` — posts deduplicated notifications on channel `balal_updates` (tapping opens `BalalUpdatesActivity` via `ACTION_OPEN_BALAL_UPDATES`).
- `UpdateCheckJobService` — battery-friendly `JobService` scheduled periodically via `JobScheduler` when automatic checks are enabled.
- UI Screen: [`BalalUpdatesActivity.java`](../TMessagesProj/src/main/java/org/telegram/ui/BalalUpdatesActivity.java) accessible at **Settings -> BalalGram Settings -> Updates**.

## Update Manifest Schema (`schema_version = 1`)

```json
{
  "schema_version": 1,
  "application_id": "com.balalgram.messenger",
  "product_name": "BalalGram",
  "channel": "stable",
  "tag": "v13.2.2-stable",
  "version_name": "13.2.2",
  "version_code": 73038,
  "min_supported_version_code": 1,
  "release_date": "2026-12-01T00:00:00Z",
  "release_notes": "Markdown release notes",
  "min_android_sdk": 23,
  "supported_abis": ["arm64-v8a"],
  "mandatory": false,
  "withdrawn": false,
  "superseded_by": "",
  "expires_at": "",
  "signing_cert_sha256": "<64-hex-lowercase>",
  "assets": [
    {
      "name": "BalalGram-arm64-release.apk",
      "abi": "arm64-v8a",
      "url": "https://github.com/The-NeXeR/Balal-Gram/releases/download/...",
      "size_bytes": 41895205,
      "sha256": "<64-hex-lowercase>",
      "min_android_sdk": 23,
      "version_code": 73038
    }
  ],
  "key_id": "k1",
  "signature": "<base64-ed25519-signature>"
}
```

## Canonical Signature Input (`BALAL_UPDATE_MANIFEST_V1`)

Both `scripts/generate_update_manifest.py` and `UpdateManifest.toCanonicalPayloadBytes()` construct the exact same UTF-8 line-delimited string binding every security-relevant field and `SHA-256(release_notes)` before Ed25519 signing/verification, eliminating JSON key-order or escaping discrepancies.

## Error & Failure States

Manual checks never show `"Your version is the latest"` when network, API rate limit, parsing, or signature verification fails. Every error maps cleanly to explicit diagnostics (`NO_INTERNET`, `RATE_LIMITED`, `GITHUB_UNAVAILABLE`, `NO_RELEASE_PUBLISHED`, `INVALID_METADATA`, `SIGNATURE_INVALID`, `SIGNATURE_MISMATCH`, `UNSUPPORTED_ABI`, `INCOMPATIBLE_UPGRADE`).
