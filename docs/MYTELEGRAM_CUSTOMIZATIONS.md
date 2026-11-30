# BalalGram / MyTelegram Customizations Registry

Machine-readable source of truth: [`.github/customizations-registry.json`](../.github/customizations-registry.json).

Every upstream sync (`scripts/sync_upstream.py`) cross-checks incoming official Telegram file changes against the entries below and flags overlapping upstream files in the generated PR report.

## Registered Customization Modules

| ID | Feature Group | Primary Owned Packages / Files | High-Risk Modified Upstream Classes | Tests |
|---|---|---|---|---|
| `identity_branding` | Package ID, Branding, BuildConfig, Localized Strings | `res/xml/auth*.xml`, `res/xml/contacts.xml`, `build.gradle` additions | `AndroidManifest.xml`, `BuildVars.java`, `LocaleController.java`, `gradle.properties`, `TMessagesProj/build.gradle`, `TMessagesProj_App/build.gradle`, 10x `strings.xml` | `validate_sync.py` |
| `websocket_http2_mtproto` | WebSocket & HTTP/2 MTProto Transport (`nghttp2`) | `jni/tgnet/H2Transport.*`, `jni/third_party/nghttp2/` | `Connection.cpp/.h`, `ConnectionsManager.cpp/.h/.java`, `CMakeLists.txt`, `ProxyListActivity.java`, `ProfileActivity.java` | Manual release build + native link |
| `list_a_core_tweaks` | BalalSettings & Core Forwarding / Privacy / Chat List Tweaks | `BalalSettingsActivity.java`, `balalgram/{BalalApi,AsCopy,ShareOptions}.java`, corn drawables | `ChatActivity.java`, `DialogsActivity.java`, `SendMessagesHelper.java`, `MessagesController.java`, `SharedConfig.java`, `PhotoViewer.java`, `AlertsCreator.java` | Compilation + on-device pending |
| `batch2_appearance_chat_media_bots` | Monet Themes, 30 Folder Icons, Formatting Menu, Media/Voice/QR/Bots/Backup | `assets/monet_*.attheme`, `balalgram/*.java` (15 helpers), `FormattingMenuActivity.java`, `folder_*.xml` | `MessagesStorage.java`, `DatabaseMigrationHelper.java`, `MediaController.java`, `Theme.java`, `AudioPlayerAlert.java`, `ChatActivity.java`, `LoginActivity.java`, `BotWebView*.java`, `jni/audio.c` | `BalalStressTests.java` (2204 assertions) + release APK build |
| `custom_balal_app_icon` | Custom Corn Launcher Icon & Switcher | `scripts/generate_balal_icon.py`, `res/drawable/icon_balal_background*.xml`, `res/mipmap-anydpi-v26/icon_balal_launcher*.xml`, generated mipmaps | `AndroidManifest.xml` (`BalalIcon` alias), `LauncherIconController.java` (`BALAL`), `BalalSettingsActivity.java`, `ProfileActivity.java`, `strings.xml` | AAPT2 `dump resources` + `dump xmltree` + release build |
| `in_app_updater` | Independent GitHub Releases In-App Updater | `balalgram/updates/*.java` (12 classes), `BalalUpdatesActivity.java` | `TMessagesProj/build.gradle`, `TMessagesProj_App/build.gradle`, `AndroidManifest.xml` (`UpdateCheckJobService`), `ApplicationLoader.java`, `LaunchActivity.java`, `BalalSettingsActivity.java`, `ProfileActivity.java` | `BalalUpdaterTests.java`, `test_ed25519.py`, `test_update_manifest.py` |

## Synchronization Rule

When upstream modifies any file listed under `modified_upstream_files` for a feature, **do not assume a clean Git merge is safe**. Inspect both behavior and resource/preference compatibility before merging the synchronization PR.
