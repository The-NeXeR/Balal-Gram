# Upstream Baseline Audit

- **Audit Date:** 2026-12-01
- **Product / Client:** BalalGram (MyTelegram)
- **Destination Repository (`origin`):** `https://github.com/The-NeXeR/Balal-Gram.git`
- **Canonical Official Upstream URL:** `https://github.com/TelegramMessenger/Telegram-Android.git` *(canonical redirect destination verified from `https://github.com/DrKLO/Telegram`)*
- **Upstream Default Branch:** `master`
- **Upstream Baseline Commit SHA (13.2.2 / `7303`):** `21f7d109da6ab3506c9e9577f98c6a38771ab335` (`update to 13.2.2 (7303)`, `2026-11-12T02:43:03Z`)
- **Latest Upstream Commit Observed During Audit:** `5fc363df8fdccbe9bf636a4be1a958c2832f3cd5` (`update to 13.3.1 (7346)`, `2026-11-29T17:00:09Z`)
- **MyTelegram Root / Base History SHA:** `31060a3` (`adding websocket/http/2`, orphan initial commit)
- **MyTelegram `master` HEAD Before Automation Work:** `7f03acf` (`add monet themes, folder icons, chat tools, media and bot options`)
- **Active Development Branch Created:** `feature/upstream-sync-updater-icon`

## Repository History & Import Findings

- `Balal_gram` is an independently initialized repository whose root commit `31060a3` imported Telegram Android `13.2.2` (`7303`) together with native WebSocket/HTTP2 transport (`H2Transport`, `nghttp2`), without sharing a Git commit ancestor with `TelegramMessenger/Telegram-Android`.
- **Policy:** Existing commit history on `master` is preserved without rewriting. Future upstream synchronizations use `scripts/sync_upstream.py --anchor-baseline` on temporary `upstream-sync/*` branches so `git merge` performs an accurate 3-way merge relative to `21f7d109da6ab3506c9e9577f98c6a38771ab335` without disturbing `master`.
- Direct automated merges of `13.3.1` into `master` are **not** performed during setup; sync runs open reviewable PRs from `upstream-sync/*`.

## Branch Structure

- `master` — stable / integration branch on `origin` (protected from direct automation pushes).
- `upstream-sync/<short-sha>` — ephemeral synchronization branches created by automation for PR review.
- `feature/*` — BalalGram feature development branches.

## Build System & Requirements Audited

- **Application ID (`APP_PACKAGE`):** `com.balalgram.messenger`
- **Version:** `APP_VERSION_NAME=13.2.2`, `APP_VERSION_CODE=7303` (`arm64` -> `73038`, `afat` -> `73039`)
- **Gradle Wrapper:** `gradle-8.13-bin.zip` (POSIX `gradlew` + `gradle/wrapper/gradle-wrapper.jar`; no `gradlew.bat`)
- **Android Gradle Plugin:** `8.13.2`
- **Kotlin Gradle Plugin:** `2.1.0` (used in `buildSrc` and `TMessagesProj_AppTests`; `TMessagesProj` / `TMessagesProj_App` app sources target `JavaVersion.VERSION_1_8`)
- **Android SDK / NDK:** `compileSdk 37`, `targetSdkVersion 36`, `minSdkVersion 23`, `buildToolsVersion '36.0.0'`, `ndkVersion "30.0.16248370"`
- **Native Targets & Submodules:** CMake targets `tmessages.49`, `twidget`; 21 initialized Git submodules (`td`, `tgcalls`, `ffmpeg`, `boringssl`, `libvpx`, `tlottie`, `twidget`, `media`, etc.)
- **Modules:** `:TMessagesProj`, `:TMessagesProj_App`, `:TMessagesProj_AppHuawei`, `:TMessagesProj_AppHockeyApp`, `:TMessagesProj_AppStandalone`, `:TMessagesProj_AppTests`, `:jlatexmath`, and `:TMessagesProj_Modules:media3:*`
- **Verified Release Task & Output:** `:TMessagesProj_App:assembleArm64Release` -> `TMessagesProj_App/build/outputs/apk/arm64/release/BalalGram-arm64-release.apk`
- **Signing / Credentials:** Upstream includes dummy `TMessagesProj/config/release.keystore` (`android`) for local builds; `APP_ID` / `APP_HASH` are read from gitignored `local.properties` (locally) or `-P` / environment variables (in CI). Production releases enforce `BALAL_REQUIRE_RELEASE_SIGNING=true` via protected GitHub Secrets.
- **Pre-existing Update Mechanism:** Upstream `LaunchActivity.checkAppUpdate` handles standard Telegram self-updates (`isStandaloneBuild()` / `isBetaBuild()`). BalalGram's dedicated GitHub updater lives cleanly inside `org.telegram.messenger.balalgram.updates.*` + `BalalUpdatesActivity.java`.

## Custom Feature Directories & Important Modified Files

- `TMessagesProj/src/main/java/org/telegram/messenger/balalgram/` — BalalGram isolated helpers and `updates/` package
- `TMessagesProj/src/main/java/org/telegram/ui/BalalSettingsActivity.java`, `FormattingMenuActivity.java`, `BalalUpdatesActivity.java`
- `TMessagesProj/jni/tgnet/H2Transport.*`, `TMessagesProj/jni/third_party/nghttp2/`
- Full file-level mapping is tracked in [`.github/customizations-registry.json`](../.github/customizations-registry.json) and [MYTELEGRAM_CUSTOMIZATIONS.md](MYTELEGRAM_CUSTOMIZATIONS.md).
