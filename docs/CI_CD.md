# CI/CD Workflows & Validation Gates

All workflows reside under `.github/workflows/` and pass [`scripts/validate_workflows.py`](../scripts/validate_workflows.py).

## Workflows Overview

| Workflow | File | Triggers | Purpose |
|---|---|---|---|
| Upstream Sync | `upstream-sync.yml` | Daily `06:00 UTC` cron + `workflow_dispatch` | Detects new upstream commits on `TelegramMessenger/Telegram-Android`, attempts safe sync on `upstream-sync/<sha>`, runs validation, uploads report, opens PR to `master` |
| Android Build | `android-build.yml` | `push` / `pull_request` (`master`, `development`), `workflow_call`, `workflow_dispatch` | Initializes native submodules, builds `:TMessagesProj_App:assembleArm64Debug` (default) or dispatched variant, uploads APK artifacts |
| Automated Tests | `tests.yml` | `push` / `pull_request`, `workflow_call`, `workflow_dispatch` | Runs Ed25519 self-tests, `validate_sync.py`, `validate_workflows.py`, Python sync/manifest unit tests (`unittest`), and Java 8 updater tests |
| Security & CodeQL | `security.yml` | `push` / `pull_request`, weekly Monday cron, `workflow_dispatch` | Secret & keystore leak checks, workflow security lint, CodeQL Java analysis |
| Release Pipeline | `release.yml` | `workflow_dispatch` (`stable` / `beta`) | Gates on `tests.yml` + `security.yml`, requires `production` or `beta` environment approval, signs with release keystore secret, verifies APK (`--reject-dummy-cert`), signs manifest, publishes GitHub Release |
| Metadata Manager | `update-metadata.yml` | `workflow_dispatch` (`withdraw` / `verify`) | Downloads published manifest, updates/re-signs `withdrawn`/`superseded_by` or verifies signature |

## Security Controls Applied in Workflows

- Explicit least-privilege `permissions:` per workflow (`contents: read` by default).
- Strict `concurrency:` groups avoiding simultaneous conflicting sync/release runs.
- Third-party actions pinned to full 40-character commit SHAs.
- Zero `pull_request_target` workflows.
- All workflow inputs and event payloads passed through `env:` variables (zero direct `${{ inputs.* }}` / `${{ github.event.* }}` interpolation in `run:` scripts).
- Signing keys, keystore passwords, `BALAL_APP_ID`, `BALAL_APP_HASH`, and `BALAL_UPDATE_ED25519_PRIVATE_KEY` are never exposed to untrusted PR builds.
