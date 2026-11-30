# Secrets, Signing Keys & Security Policy

## Strict Secret Hygiene Rules

1. **Never commit:** `local.properties`, `.jks` / `.keystore` release keys, `.p12`, `.pem`, `.key`, `APP_ID`, `APP_HASH`, keystore passwords, Ed25519 private seeds, or GitHub PATs.
2. **Release builds require real keys:** When `BALAL_REQUIRE_RELEASE_SIGNING=true` (enforced by `.github/workflows/release.yml`), `TMessagesProj_App/build.gradle` rejects missing signing secrets or any path resolving to `TMessagesProj/config/release.keystore`, and `scripts/verify_release_apk.py --reject-dummy-cert` independently verifies the built APK does not carry the public dummy certificate.
3. **Pull Request Isolation:** Untrusted `pull_request` workflows (`android-build.yml`, `tests.yml`, `security.yml`) never receive release keystores or Ed25519 signing keys.

## Required Keys & Generation Commands

### 1. Android Release Signing Keystore (`release.jks`)

Generate your private BalalGram release keystore **offline on a trusted machine** (back it up securely — losing it prevents compatible updates for existing users):

```bash
keytool -genkeypair -v \
  -keystore balalgram-release.jks \
  -alias balalgram \
  -keyalg RSA -keysize 4096 -validity 10000
```

Extract its SHA-256 signing certificate fingerprint (without colons, lowercase hex):

```bash
keytool -list -v -keystore balalgram-release.jks -alias balalgram
```

Base64-encode for `BALAL_RELEASE_KEYSTORE_BASE64`:

- **Linux/macOS:** `base64 -w 0 balalgram-release.jks`
- **PowerShell:** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("balalgram-release.jks"))`

Delete plaintext `.jks` copies from temporary locations after storing the secret and encrypted backup.

### 2. Update Manifest Ed25519 Signing Keypair

Generate an Ed25519 keypair offline:

```bash
python3 scripts/ed25519_util.py keygen --key-id k1
```

Store:
- **`private_key_b64`** -> GitHub Secret `BALAL_UPDATE_ED25519_PRIVATE_KEY` (protected environment only; never embedded in the app).
- **`keyring_json`** -> GitHub Variable `BALAL_UPDATE_MANIFEST_KEYS_JSON` (embedded in APK `BuildConfig` at build time as public verification keys).
- **`key_id`** (`k1`) -> GitHub Variable `BALAL_UPDATE_KEY_ID`.

## Key Rotation Strategy (Ed25519 Manifest Key)

1. Generate a new keypair `k2`: `python3 scripts/ed25519_util.py keygen --key-id k2`.
2. Update `BALAL_UPDATE_MANIFEST_KEYS_JSON` to include **both** public keys: `{"k1":"<old_pub>","k2":"<new_pub>"}`.
3. Ship at least one signed release using `k1` so existing installed users receive the `k1 + k2` keyring in their updated `BuildConfig`.
4. Switch `BALAL_UPDATE_ED25519_PRIVATE_KEY` to `k2`'s private key and `BALAL_UPDATE_KEY_ID` to `k2`.
5. After `min_supported_version_code` exceeds all `k1`-only releases, remove `k1` from `BALAL_UPDATE_MANIFEST_KEYS_JSON`.

## Conflict Security Boundaries

`scripts/sync_upstream.py` flags upstream edits touching MTProto (`tgnet/`), TLS/crypto (`boringssl/`), `SecretChatHelper`, `PasscodeController`, `LoginActivity`, `UserConfig`, `MessagesStorage`, `updates/`, manifests, Gradle configs, and workflows as **security-sensitive** requiring mandatory manual human inspection.
