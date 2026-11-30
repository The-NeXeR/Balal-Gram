# Upstream Synchronization Architecture

The synchronization engine lives in [`.github/upstream-sync.json`](../.github/upstream-sync.json), [`scripts/sync_upstream.py`](../scripts/sync_upstream.py), [`scripts/generate-sync-report.py`](../scripts/generate-sync-report.py), and [`scripts/validate_sync.py`](../scripts/validate_sync.py).

## State Lifecycle

`UPSTREAM_DETECTED` -> `SYNC_BRANCH_CREATED` -> (`MERGE_SUCCESSFUL` | `MERGE_CONFLICT`) -> `BUILD_RUNNING` -> (`BUILD_FAILED` | `TESTS_FAILED` | `READY_FOR_REVIEW`) -> `APPROVED` -> `RELEASED`

## Step-by-Step Procedure

1. **Preflight Checks:** Refuses execution on a dirty working tree, detached `HEAD` (when creating branches), missing `telegram` remote, unexpected remote URL, or protected target branch names (`master`, `main`).
2. **Fetch & Commit Comparison:** Fetches `telegram/<upstream_branch>` (or specific `--target-sha`) and compares against `last_synced_upstream_sha` in `.github/upstream-sync.json`. If identical, exits `0` (`UP_TO_DATE`) without creating branches or PRs.
3. **Sync Branch Creation:** Creates `upstream-sync/<target_sha_12>` from `integration_branch`. Fails safely if the branch already exists unless `--retry` is explicitly supplied.
4. **History-Preserving Merge:**
   - When a common ancestor exists, performs `git merge --no-commit --no-ff <target_sha>`.
   - Because BalalGram `31060a3` is an orphan root commit, passing `--anchor-baseline` creates a one-time `git merge --allow-unrelated-histories -s ours <last_synced_upstream_sha>` anchor **only on the temporary sync branch** before running `git merge --no-commit --no-ff <target_sha>`. Without `--anchor-baseline`, the script stops safely with exit code `5`.
5. **Change Classification & Feature Impact Analysis:**
   - Identifies `added`, `modified`, `deleted`, `renamed`, and `conflicting` files.
   - Cross-references changed upstream paths against [`.github/customizations-registry.json`](../.github/customizations-registry.json) to flag BalalGram features sharing modified upstream files.
   - Marks security-sensitive paths (`tgnet`, `boringssl`, `SecretChatHelper`, `PasscodeController`, `LoginActivity`, `UserConfig`, `MessagesStorage`, `updates/`, manifests, Gradle configs, workflows) for mandatory human review.
6. **Conflict Protection:**
   - Automation **never** passes `-X ours`, `-X theirs`, or silent conflict overrides.
   - On conflict, extracts unmerged filenames, conflict markers, implicated upstream commits, and affected BalalGram features into a Markdown report under `docs/reports/upstream-sync/` and exits with code `2` (`MERGE_CONFLICT`), blocking builds and releases.
7. **Clean Merge Validation & Report:** Runs `scripts/validate_sync.py`, updates `.github/upstream-sync.json`, commits on `upstream-sync/<sha>`, and opens/updates a PR against `master` in GitHub Actions.
