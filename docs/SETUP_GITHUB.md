# GitHub Repository Setup Guide (First-Time Configuration)

Follow this checklist in `https://github.com/The-NeXeR/Balal-Gram` **Settings** before running automated releases.

## 1. Repository Actions Permissions

Go to **Settings -> Actions -> General**:
- **Actions permissions:** Allow all actions and reusable workflows (or select pinned actions used under `.github/workflows/`).
- **Workflow permissions:** Choose **Read repository contents and packages permissions** globally (each workflow requests explicit minimal permissions at top level).
- Check **Allow GitHub Actions to create and approve pull requests** (required for `upstream-sync.yml` to open PRs cleanly using `GITHUB_TOKEN`).

## 2. Branch Protection (`master`)

Go to **Settings -> Branches -> Add branch protection rule**:
- Branch name pattern: `master`
- Enable **Require a pull request before merging** (`1` approval recommended).
- Enable **Require status checks to pass before merging**:
  - `python-and-static-tests` (`tests.yml`)
  - `secret-and-workflow-audit` (`security.yml`)
  - `build` (`android-build.yml`)
- Enable **Do not allow bypassing the above settings** / **Restrict force pushes** and **Block deletions**.

## 3. Protected Environments (`production` and `beta`)

Go to **Settings -> Environments**:

### Environment: `production` (for `stable` releases)
- Add **Required reviewers:** yourself (`The-NeXeR`).
- Deployment branches: **Protected branches only** (or `master`).

### Environment: `beta` (for `beta` prereleases)
- Optionally add required reviewers or restrict to `master` / `development`.

## 4. Repository & Environment Secrets (Placeholders)

Configure these under **Environments -> `production`** and **`beta`** (and `BALAL_APP_ID` / `BALAL_APP_HASH` under **Repository Secrets** only if trusted CI builds need them; leave absent from untrusted fork PRs):

| Name | Scope | Purpose / How to Generate |
|---|---|---|
| `BALAL_APP_ID` | Environment / Repo Secret | Your numeric Telegram API ID from `https://my.telegram.org` |
| `BALAL_APP_HASH` | Environment / Repo Secret | Your 32-char Telegram API Hash from `https://my.telegram.org` |
| `BALAL_RELEASE_KEYSTORE_BASE64` | Environment Secret (`production`, `beta`) | Base64 of your private `.jks` release keystore (see `docs/SECRETS_AND_SECURITY.md`) |
| `BALAL_RELEASE_STORE_PASSWORD` | Environment Secret (`production`, `beta`) | Keystore password chosen during `keytool -genkeypair` |
| `BALAL_RELEASE_KEY_ALIAS` | Environment Secret (`production`, `beta`) | Alias inside `.jks` (e.g. `balalgram`) |
| `BALAL_RELEASE_KEY_PASSWORD` | Environment Secret (`production`, `beta`) | Private key password inside `.jks` |
| `BALAL_UPDATE_ED25519_PRIVATE_KEY` | Environment Secret (`production`, `beta`) | `private_key_b64` output from `python3 scripts/ed25519_util.py keygen --key-id k1` |

## 5. Repository Variables (Public Verification Identity)

Configure under **Settings -> Secrets and variables -> Actions -> Variables**:

| Variable Name | Value |
|---|---|
| `BALAL_UPDATE_KEY_ID` | `k1` |
| `BALAL_UPDATE_MANIFEST_KEYS_JSON` | `{"k1":"<public_key_b64_from_ed25519_keygen>"}` |
| `BALAL_UPDATE_SIGNING_CERT_SHA256` | `<64_char_lowercase_hex_sha256_of_your_real_jks_cert>` |

## 6. Operational Runbooks

### Perform Your First Upstream Synchronization Check & PR
1. Push this branch (`feature/upstream-sync-updater-icon`), merge via PR into `master`.
2. In **Actions -> Upstream Sync -> Run workflow**:
   - Leave `upstream_branch: master` and `target_sha:` blank (or enter `5fc363df8fdccbe9bf636a4be1a958c2832f3cd5` to target Telegram `13.3.1`).
3. Inspect the workflow artifact (`upstream-sync-report-*`) and either review the opened PR (if clean) or follow `docs/RECOVERY.md` (if `13.2.2 -> 13.3.1` touches customized files like `ChatActivity` or `DialogsActivity`).

### Publish Your First Verified BalalGram Release
1. Complete Sections 3–5 above so real signing secrets and Ed25519 keys exist in GitHub.
2. In **Actions -> Release Pipeline -> Run workflow**:
   - `channel`: `beta` (for first test) or `stable`
   - `version_name`: e.g. `13.2.2`
   - `version_code`: e.g. `7304` *(strictly higher than any previously installed build; produces `73048` for arm64 / `73049` for afat)*
   - `abi_mode`: `arm64`
3. Approve the `production` / `beta` environment deployment prompt.
4. Confirm GitHub Release `v13.2.2-beta` / `v13.2.2-stable` contains the signed APK, `update-manifest-<channel>.json`, and `SHA256SUMS-<channel>.txt`.

### Test Your First End-to-End In-App Update on a Phone
1. Install an earlier version built with the **same** release keystore and same `BALAL_UPDATE_MANIFEST_KEYS_JSON` / `BALAL_UPDATE_SIGNING_CERT_SHA256` (e.g. `version_code = 7303`, APK `73038`).
2. Publish a higher version release (`version_code = 7304`, APK `73048`) to GitHub Releases.
3. On the phone, open **Settings -> BalalGram Settings -> Updates**.
4. Select matching channel (`Stable` or `Beta`), tap **Check for updates**, inspect release notes/size, tap **Download update**, grant install permission if prompted on Android 8+, and tap **Install update**.
5. Verify your logged-in account, chats, custom folder icons, and BalalGram settings persist after upgrading to `73048`.
