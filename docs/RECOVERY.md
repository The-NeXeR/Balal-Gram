# Failure Recovery & Rollback Procedures

## 1. Failed Upstream Sync (`MERGE_CONFLICT`)

- **Behavior:** `master` is untouched. The failing synchronization branch `upstream-sync/<short-sha>` and generated conflict report (`docs/reports/upstream-sync/sync-<short-sha>.md`) are preserved.
- **Recovery Steps:**
  1. Check out the sync branch locally: `git fetch origin && git checkout upstream-sync/<short-sha>`.
  2. Review the conflict report to identify conflicting files, implicated upstream commits, affected BalalGram features, and any security-sensitive warnings.
  3. Anchor/merge cleanly locally (`git merge telegram/<upstream_sha>`) and resolve conflicts carefully by hand — never blindly pick `ours` or `theirs`.
  4. Validate and build:
     ```bash
     python3 scripts/validate_sync.py --repo .
     python3 tests/run_java_updater_tests.py --repo .
     ```
  5. Update `.github/upstream-sync.json` `last_synced_upstream_sha`, commit, and push `upstream-sync/<short-sha>` to update the PR.

## 2. Failed Build or Test Gate

- **Behavior:** Pull Request checks or release pre-gates block merge and release publication automatically; Gradle logs and test output remain attached to the failed workflow run.
- **Recovery Steps:** Fix the failing code/conflict on the feature or sync branch, re-run `tests.yml` and `android-build.yml`, and re-review before merging.

## 3. Failed / Buggy Release Publication

- Android **does not** permit downgrading to a lower `versionCode` over an installed APK.
- **Immediate Mitigation (Withdraw Bad Manifest):**
  1. Run workflow **Update Release Metadata** (`update-metadata.yml`) with `tag = <bad_tag>`, `channel = stable|beta`, `action = withdraw`.
  2. Installed updaters immediately reject the withdrawn manifest (`RELEASE_WITHDRAWN`) rather than serving the broken APK.
- **Permanent Fix (Forward Rollback):**
  1. Revert or fix the regression on `master`.
  2. Trigger **Release Pipeline** (`release.yml`) with a **strictly higher** `version_code`.

## 4. Failed In-App Update Download / Install

- Failed, incomplete, checksum-mismatched, or signature-mismatched `.apk` / `.apk.part` files are automatically deleted from `files/cache/balal_updates/`.
- Installed user data, accounts, and databases are untouched.
- If installation permission (`REQUEST_INSTALL_PACKAGES`) is missing or user cancels Android's package installer prompt, `BalalUpdatesActivity` retains the verified staged APK cleanly so the user can retry without re-downloading.
