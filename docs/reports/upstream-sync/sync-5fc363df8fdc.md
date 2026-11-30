# Upstream Sync Report — `5fc363df8fdc`

- **State:** `MERGE_SUCCESSFUL`
- **Timestamp (UTC):** `2026-11-30T23:25:38Z`
- **Sync Branch:** `upstream-sync/5fc363df8fdc`
- **Upstream Repository:** https://github.com/telegrammessenger/telegram-android
- **Previous Upstream SHA:** `21f7d109da6ab3506c9e9577f98c6a38771ab335`
- **New Upstream SHA:** [`5fc363df8fdccbe9bf636a4be1a958c2832f3cd5`](https://github.com/telegrammessenger/telegram-android/commit/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5)
- **Previous BalalGram Integration SHA:** `8d21151be55c0a59f8f8ea0269a1f2ce06b72671`
- **Current Synchronization SHA:** `c4b40590ee97ae0a869f6b98041cec69b010ae45`
- **New Upstream Commits:** `4`
- **Build Status:** `pending`
- **Test Status:** `pending`

> [!WARNING]
> **Security-Sensitive Changes Detected (13 file(s)):** Human review is mandatory before merging or releasing.

- [`TMessagesProj/src/main/AndroidManifest.xml`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/AndroidManifest.xml)
- [`TMessagesProj/src/main/java/org/telegram/messenger/DatabaseMigrationHelper.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/DatabaseMigrationHelper.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/TLRPC.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/TLRPC.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/Vector.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/Vector.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_aicompose.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_aicompose.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_bots.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_bots.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_forum.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_forum.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_iv.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_iv.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_stars.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_stars.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_update.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_update.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_wallet.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_wallet.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java)

## Warnings

- Orphan repository history bridged cleanly using `-s ours` baseline anchor at upstream `21f7d109da6a` before 3-way merge.
- Resolved 4 merge conflicts manually (BuildVars.java, DatabaseMigrationHelper.java with MessagesStorage DB v183 migration continuity, strings.xml, gradle.properties).

## Upstream Commits

- [`5fc363df8fdc`](https://github.com/telegrammessenger/telegram-android/commit/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5) (2026-11-29T21:00:09+04:00) [Other]: update to 13.3.1 (7346)
- [`3f3fc7df89dc`](https://github.com/telegrammessenger/telegram-android/commit/3f3fc7df89dc684cb355e977184d61810a465380) (2026-11-29T20:53:28+04:00) [Build system]: update submodules
- [`b96d8643b04f`](https://github.com/telegrammessenger/telegram-android/commit/b96d8643b04f64d125924f2d85b0c8ea60950433) (2026-11-29T20:47:00+04:00) [Other] **[SECURITY-SENSITIVE]**: update to 13.3.0 (7341)
- [`20b94f2d2187`](https://github.com/telegrammessenger/telegram-android/commit/20b94f2d21871057437cd664458145797bbf128e) (2026-11-29T20:37:40+04:00) [Build system]: update submodules

## Changes by Category

### Android compatibility (2 file(s))
- [`TMessagesProj/proguard-rules.pro`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/proguard-rules.pro)
- [`TMessagesProj/src/main/AndroidManifest.xml`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/AndroidManifest.xml)

### Authentication (2 file(s))
- [`TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java)
- [`TMessagesProj/src/main/java/org/telegram/utils/twidget/WidgetSandboxSession.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/utils/twidget/WidgetSandboxSession.java)

### Build system (3 file(s))
- [`TMessagesProj/jni/CMakeLists.txt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/CMakeLists.txt)
- [`buildSrc/src/main/kotlin/com/example/GenerateSchemeTask.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/buildSrc/src/main/kotlin/com/example/GenerateSchemeTask.kt)
- [`gradle.properties`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/gradle.properties)

### Calls (10 file(s))
- [`TMessagesProj/jni/voip/org_telegram_messenger_voip_Instance.cpp`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/voip/org_telegram_messenger_voip_Instance.cpp)
- [`TMessagesProj/jni/voip/webrtc/examples/aarproject/gradle.properties`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/voip/webrtc/examples/aarproject/gradle.properties)
- [`TMessagesProj/src/main/aidl/org/telegram/utils/twidget/IWidgetEngineCallback.aidl`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/aidl/org/telegram/utils/twidget/IWidgetEngineCallback.aidl)
- [`TMessagesProj/src/main/java/org/telegram/messenger/voip/NativeInstance.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/voip/NativeInstance.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/CallLogActivity.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/CallLogActivity.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/voip/GroupCallPipContent.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/voip/GroupCallPipContent.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/voip/LiveCaptionsDrawable.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/voip/LiveCaptionsDrawable.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/voip/LiveCaptionsView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/voip/LiveCaptionsView.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/GroupCallActivity.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/GroupCallActivity.java)
- [`TMessagesProj/src/main/java/org/webrtc/voiceengine/WebRtcAudioRecord.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/webrtc/voiceengine/WebRtcAudioRecord.java)

### Encryption and security (1 file(s))
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/PasscodeView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/PasscodeView.java)

### Localization (2 file(s))
- [`TMessagesProj/src/main/res/values/ids.xml`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/res/values/ids.xml)
- [`TMessagesProj/src/main/res/values/strings.xml`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/res/values/strings.xml)

### MTProto (46 file(s))
- [`TMessagesProj/src/main/java/org/telegram/tgnet/TLRPC.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/TLRPC.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/Vector.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/Vector.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_aicompose.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_aicompose.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_bots.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_bots.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_forum.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_forum.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_iv.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_iv.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_stars.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_stars.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_update.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_update.java)
- [`TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_wallet.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_wallet.java)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_BotProfileWidget.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_BotProfileWidget.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_ChatFull.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_ChatFull.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_DraftMessage.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_DraftMessage.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_FeedItem.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_FeedItem.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_FeedPosition.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_FeedPosition.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_InputAiComposeStyle.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_InputAiComposeStyle.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_InputFeedEvent.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_InputFeedEvent.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_MessageAction.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_MessageAction.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_PageBlock.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_PageBlock.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_PeerSettings.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_PeerSettings.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_StarGift.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_StarGift.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_TranscriptionModel.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_TranscriptionModel.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_Update.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_Update.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_WalletOnchainGiftAction.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_WalletOnchainGiftAction.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_WalletTransaction.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_WalletTransaction.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_WalletTransactionPeer.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_WalletTransactionPeer.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Model.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Model.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Models.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Models.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Provider.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Provider.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_ProviderKey.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_ProviderKey.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Providers.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Providers.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Settings.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_agent_Settings.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_FeedMessages.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_FeedMessages.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_ForYouFeed.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_ForYouFeed.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_InterestCategories.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_InterestCategories.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_InterestCategory.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_feed_InterestCategory.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_messages_Dialogs.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_messages_Dialogs.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_messages_ForumTopics.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_messages_ForumTopics.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_messages_PeerDialogs.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_messages_PeerDialogs.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_payments_StarGiftOnchainOfferTx.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_payments_StarGiftOnchainOfferTx.kt)
- [`TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_payments_StarGiftOnchainOfferTxInitState.kt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj_AppTests/src/androidTest/kotlin/org/telegram/tgnet/model/generated/TlGen_payments_StarGiftOnchainOfferTxInitState.kt)
- ... and 6 more

### Media (13 file(s))
- [`TMessagesProj/src/main/java/org/telegram/messenger/MediaController.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/MediaController.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/VideoEncodingService.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/VideoEncodingService.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/AudioRecorderSettingsActivity.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/AudioRecorderSettingsActivity.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageAudio.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageAudio.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/RecordedAudioPlayerView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/RecordedAudioPlayerView.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationAudio.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationAudio.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/PhotoViewer.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/PhotoViewer.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Stories/recorder/TestCameraFragment.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Stories/recorder/TestCameraFragment.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Wallet/WalletGiftStickers.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Wallet/WalletGiftStickers.java)
- [`TMessagesProj/src/main/java/org/telegram/utils/recorder/audio/AudioCapture.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/utils/recorder/audio/AudioCapture.java)
- [`TMessagesProj/src/main/java/org/telegram/utils/recorder/round/RoundVideoCameraController.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/utils/recorder/round/RoundVideoCameraController.java)
- [`TMessagesProj/src/main/java/org/telegram/utils/recorder/round/RoundVideoMp4Writer.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/utils/recorder/round/RoundVideoMp4Writer.java)
- [`TMessagesProj/src/main/res/raw/chat_audio_record_delete_outline.json`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/res/raw/chat_audio_record_delete_outline.json)

### Messaging (10 file(s))
- [`TMessagesProj/src/main/java/org/telegram/messenger/MessageObject.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/MessageObject.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Adapters/DialogsAdapter.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Adapters/DialogsAdapter.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageCell.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageCell.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Cells/DialogsEmptyCell.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Cells/DialogsEmptyCell.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ChatActivity.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ChatActivity.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/ChatActivityEnterView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/ChatActivityEnterView.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/DialogsItemAnimator.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/DialogsItemAnimator.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/BoostDialogs.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/BoostDialogs.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/DialogsActivity.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/DialogsActivity.java)

### Notifications (2 file(s))
- [`TMessagesProj/src/main/java/org/telegram/messenger/NotificationCenter.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/NotificationCenter.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java)

### Other (71 file(s))
- [`.gitmodules`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/.gitmodules)
- [`TMessagesProj/jni/prebuild/build_all.sh`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/build_all.sh)
- [`TMessagesProj/jni/prebuild/build_tinyasr.sh`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/build_tinyasr.sh)
- [`TMessagesProj/jni/prebuild/build_tinylid.sh`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/build_tinylid.sh)
- [`TMessagesProj/jni/prebuild/include/tinyasr/tinyasr.h`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/include/tinyasr/tinyasr.h)
- [`TMessagesProj/jni/prebuild/lib/arm64-v8a/libtinyasr.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/arm64-v8a/libtinyasr.a)
- [`TMessagesProj/jni/prebuild/lib/arm64-v8a/libtinylid.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/arm64-v8a/libtinylid.a)
- [`TMessagesProj/jni/prebuild/lib/armeabi-v7a/libtinyasr.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/armeabi-v7a/libtinyasr.a)
- [`TMessagesProj/jni/prebuild/lib/armeabi-v7a/libtinylid.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/armeabi-v7a/libtinylid.a)
- [`TMessagesProj/jni/prebuild/lib/x86/libtinyasr.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/x86/libtinyasr.a)
- [`TMessagesProj/jni/prebuild/lib/x86/libtinylid.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/x86/libtinylid.a)
- [`TMessagesProj/jni/prebuild/lib/x86_64/libtinyasr.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/x86_64/libtinyasr.a)
- [`TMessagesProj/jni/prebuild/lib/x86_64/libtinylid.a`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/prebuild/lib/x86_64/libtinylid.a)
- [`TMessagesProj/jni/tinyasr`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/tinyasr)
- [`TMessagesProj/jni/tinyasr_jni.c`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/tinyasr_jni.c)
- [`TMessagesProj/jni/tinylid`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/tinylid)
- [`TMessagesProj/jni/tinylid_jni.c`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/tinylid_jni.c)
- [`TMessagesProj/jni/twidget/patches/README.md`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/twidget/patches/README.md)
- [`TMessagesProj/jni/twidget/twidget`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/twidget/twidget)
- [`TMessagesProj/jni/twidget/twidget-bridge.cpp`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/twidget/twidget-bridge.cpp)
- [`TMessagesProj/jni/twidget/twidget-client.cpp`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/twidget/twidget-client.cpp)
- [`TMessagesProj/jni/twidget/twidget-seccomp.cpp`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/twidget/twidget-seccomp.cpp)
- [`TMessagesProj/jni/twidget/widget-sandbox`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/twidget/widget-sandbox)
- [`TMessagesProj/jni/wallet/WalletEngineBridge.cpp`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/jni/wallet/WalletEngineBridge.cpp)
- [`TMessagesProj/src/main/aidl/org/telegram/utils/twidget/IWidgetEngine.aidl`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/aidl/org/telegram/utils/twidget/IWidgetEngine.aidl)
- [`TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/renderer-bundle.js`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/renderer-bundle.js)
- [`TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/sandbox-bundle.js`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/sandbox-bundle.js)
- [`TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/sandbox-bundle.qbc`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/sandbox-bundle.qbc)
- [`TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/validator-bundle.js`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/validator-bundle.js)
- [`TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/validator-bundle.qbc`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/validator-bundle.qbc)
- [`TMessagesProj/src/main/assets/WidgetSandbox/manifest.txt`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/WidgetSandbox/manifest.txt)
- [`TMessagesProj/src/main/java/androidx/recyclerview/widget/LinearLayoutManager.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/androidx/recyclerview/widget/LinearLayoutManager.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/AppGlobalConfig.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/AppGlobalConfig.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/DatabaseMigrationHelper.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/DatabaseMigrationHelper.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/FileRefController.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/FileRefController.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/GoogleMapsProvider.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/GoogleMapsProvider.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/IMapsProvider.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/IMapsProvider.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/MediaDataController.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/MediaDataController.java)
- [`TMessagesProj/src/main/java/org/telegram/messenger/MessageCustomParamsHelper.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/messenger/MessageCustomParamsHelper.java)
- ... and 31 more

### UI (125 file(s))
- [`TMessagesProj/src/main/assets/darkblue.attheme`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/darkblue.attheme)
- [`TMessagesProj/src/main/assets/night.attheme`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/assets/night.attheme)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/ActionBarMenuSubItem.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/ActionBarMenuSubItem.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/BaseFragment.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/BaseFragment.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/BottomSheet.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/BottomSheet.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/MenuOverlayHost.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/MenuOverlayHost.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/SimpleActionBar.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/SimpleActionBar.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/SimpleActionBarMenuOverlay.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/SimpleActionBarMenuOverlay.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/SimpleButtonMenuHost.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/SimpleButtonMenuHost.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/Theme.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/Theme.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/ActionBar/ThemeColors.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/ThemeColors.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Cells/BotAskCellDrawable.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Cells/BotAskCellDrawable.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatActionCell.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatActionCell.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessagePoll.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessagePoll.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Cells/TextCheckCell.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Cells/TextCheckCell.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/AIEditorAlert.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/AIEditorAlert.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/AiAlways.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/AiAlways.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/AlertsCreator.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/AlertsCreator.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/AnimatedTextView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/AnimatedTextView.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/Bulletin.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/Bulletin.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/BulletinFactory.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/BulletinFactory.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/ChatAttachAlertGramLayout.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/ChatAttachAlertGramLayout.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/ChatScrimPopupContainerLayout.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/ChatScrimPopupContainerLayout.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/EditTextBoldCursor.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/EditTextBoldCursor.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/EditTextEffects.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/EditTextEffects.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/FilterTabsView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/FilterTabsView.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/ItemOptions.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/ItemOptions.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/PillMenu.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/PillMenu.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/ReassignBoostBottomSheet.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/ReassignBoostBottomSheet.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/UserSelectorBottomSheet.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/UserSelectorBottomSheet.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/cells/BaseCell.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/Premium/boosts/cells/BaseCell.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/Stardust.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/Stardust.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/SuggestEmojiView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/SuggestEmojiView.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/TopicsSidePanel.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/TopicsSidePanel.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/TranscribeButton.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/TranscribeButton.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/TranslateAlert3.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/TranslateAlert3.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/UnreadCounterTextView.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/UnreadCounterTextView.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/blur3/drawable/BlurredBackgroundDrawable.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/blur3/drawable/BlurredBackgroundDrawable.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/chat/ChatInputViewsContainer.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/chat/ChatInputViewsContainer.java)
- [`TMessagesProj/src/main/java/org/telegram/ui/Components/voice/NewVoice.java`](https://github.com/telegrammessenger/telegram-android/blob/5fc363df8fdccbe9bf636a4be1a958c2832f3cd5/TMessagesProj/src/main/java/org/telegram/ui/Components/voice/NewVoice.java)
- ... and 85 more

## File Change Breakdown

- **All changed files:** 287
- **Added files:** 103
- **Modified files:** 184
- **Removed files:** 0
- **Renamed files:** 0
- **Conflicting files:** 0
- **Files shared with BalalGram customizations:** 28

### Added Files
- `TMessagesProj/jni/prebuild/build_tinyasr.sh`
- `TMessagesProj/jni/prebuild/build_tinylid.sh`
- `TMessagesProj/jni/prebuild/include/tinyasr/tinyasr.h`
- `TMessagesProj/jni/prebuild/lib/arm64-v8a/libtinyasr.a`
- `TMessagesProj/jni/prebuild/lib/arm64-v8a/libtinylid.a`
- `TMessagesProj/jni/prebuild/lib/armeabi-v7a/libtinyasr.a`
- `TMessagesProj/jni/prebuild/lib/armeabi-v7a/libtinylid.a`
- `TMessagesProj/jni/prebuild/lib/x86/libtinyasr.a`
- `TMessagesProj/jni/prebuild/lib/x86/libtinylid.a`
- `TMessagesProj/jni/prebuild/lib/x86_64/libtinyasr.a`
- `TMessagesProj/jni/prebuild/lib/x86_64/libtinylid.a`
- `TMessagesProj/jni/tinyasr`
- `TMessagesProj/jni/tinyasr_jni.c`
- `TMessagesProj/jni/tinylid`
- `TMessagesProj/jni/tinylid_jni.c`
- `TMessagesProj/jni/voip/webrtc/examples/aarproject/gradle.properties`
- `TMessagesProj/src/main/java/org/telegram/messenger/VoiceLiveTap.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/utils/CompassHeading.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/AiAlways.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/PillMenu.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/Stardust.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/voice/NewVoice.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/voice/VoiceTextPanel.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/voice/VoiceTranscriber.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/voip/LiveCaptionsDrawable.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/voip/LiveCaptionsView.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/Dictation.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationAi.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationAsr.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationAudio.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationController.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationControlsView.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationGlow.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationGlowConfig.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationLanguages.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationLid.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationModels.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationOverlay.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationRebuild.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationRecognizer.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationTextAnimator.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/DictationTranscript.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/GlassLight.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/LiveCaptions.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/SpeechPrivacySheet.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Dictation/SpeechSettingsActivity.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Gifts/GiftMarketMorphMenu.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Gifts/GiftRecipientSheet.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Gifts/OnchainGiftConfirmSheet.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Gifts/OnchainGiftOffers.java`
- ... and 53 more

### Modified Files
- `.gitmodules`
- `TMessagesProj/jni/CMakeLists.txt`
- `TMessagesProj/jni/prebuild/build_all.sh`
- `TMessagesProj/jni/twidget/patches/README.md`
- `TMessagesProj/jni/twidget/twidget`
- `TMessagesProj/jni/twidget/twidget-bridge.cpp`
- `TMessagesProj/jni/twidget/twidget-client.cpp`
- `TMessagesProj/jni/twidget/twidget-seccomp.cpp`
- `TMessagesProj/jni/twidget/widget-sandbox`
- `TMessagesProj/jni/voip/org_telegram_messenger_voip_Instance.cpp`
- `TMessagesProj/jni/wallet/WalletEngineBridge.cpp`
- `TMessagesProj/proguard-rules.pro`
- `TMessagesProj/src/main/AndroidManifest.xml`
- `TMessagesProj/src/main/aidl/org/telegram/utils/twidget/IWidgetEngine.aidl`
- `TMessagesProj/src/main/aidl/org/telegram/utils/twidget/IWidgetEngineCallback.aidl`
- `TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/renderer-bundle.js`
- `TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/sandbox-bundle.js`
- `TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/sandbox-bundle.qbc`
- `TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/validator-bundle.js`
- `TMessagesProj/src/main/assets/WidgetSandbox/WidgetJS/validator-bundle.qbc`
- `TMessagesProj/src/main/assets/WidgetSandbox/manifest.txt`
- `TMessagesProj/src/main/assets/darkblue.attheme`
- `TMessagesProj/src/main/assets/night.attheme`
- `TMessagesProj/src/main/java/androidx/recyclerview/widget/LinearLayoutManager.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/AppGlobalConfig.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/DatabaseMigrationHelper.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/FileRefController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/GoogleMapsProvider.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/IMapsProvider.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MediaController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MediaDataController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MessageCustomParamsHelper.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MessageObject.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MusicPlayerService.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/NotificationCenter.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/TopicsController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/VideoEncodingService.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/utils/tlutils/AmountUtils.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/voip/NativeInstance.java`
- `TMessagesProj/src/main/java/org/telegram/tgnet/TLRPC.java`
- `TMessagesProj/src/main/java/org/telegram/tgnet/Vector.java`
- `TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_aicompose.java`
- `TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_bots.java`
- `TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_forum.java`
- `TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_iv.java`
- `TMessagesProj/src/main/java/org/telegram/tgnet/tl/TL_stars.java`
- ... and 134 more

### Removed Files
- None

### Renamed Files
- None

### Shared Files (Modified by Both Upstream and BalalGram)
- `TMessagesProj/jni/CMakeLists.txt`
- `TMessagesProj/src/main/AndroidManifest.xml`
- `TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/DatabaseMigrationHelper.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MediaController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MediaDataController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MessageObject.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java`
- `TMessagesProj/src/main/java/org/telegram/messenger/NotificationCenter.java`
- `TMessagesProj/src/main/java/org/telegram/ui/ActionBar/Theme.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Adapters/DialogsAdapter.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageCell.java`
- `TMessagesProj/src/main/java/org/telegram/ui/ChatActivity.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/AlertsCreator.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/Bulletin.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/ChatActivityEnterView.java`
- `TMessagesProj/src/main/java/org/telegram/ui/Components/FilterTabsView.java`
- `TMessagesProj/src/main/java/org/telegram/ui/DialogsActivity.java`
- `TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java`
- `TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java`
- `TMessagesProj/src/main/java/org/telegram/ui/MainTabsActivity.java`
- `TMessagesProj/src/main/java/org/telegram/ui/PhotoViewer.java`
- `TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java`
- `TMessagesProj/src/main/java/org/telegram/ui/SettingsActivity.java`
- `TMessagesProj/src/main/java/org/telegram/utils/recorder/audio/AudioCapture.java`
- `TMessagesProj/src/main/res/values/strings.xml`
- `gradle.properties`

## Potentially Affected BalalGram Features

- **BalalGram Identity & Modern Build Setup** (`identity_branding`, risk: `high`): shared files: `TMessagesProj/src/main/AndroidManifest.xml`, `TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`, `TMessagesProj/src/main/res/values/strings.xml`, `gradle.properties`
- **WebSocket & HTTP/2 MTProto Transport** (`websocket_http2_mtproto`, risk: `high`): shared files: `TMessagesProj/jni/CMakeLists.txt`, `TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java`
- **BalalSettings & Core Privacy/Chat/Media/Forwarding Tweaks (List A)** (`list_a_core_tweaks`, risk: `high`): shared files: `TMessagesProj/src/main/java/org/telegram/messenger/MessageObject.java`, `TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java`, `TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageCell.java`, `TMessagesProj/src/main/java/org/telegram/ui/ChatActivity.java`, `TMessagesProj/src/main/java/org/telegram/ui/Components/AlertsCreator.java`, `TMessagesProj/src/main/java/org/telegram/ui/Components/ChatActivityEnterView.java`, `TMessagesProj/src/main/java/org/telegram/ui/DialogsActivity.java`, `TMessagesProj/src/main/java/org/telegram/ui/PhotoViewer.java`, `TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java`, `TMessagesProj/src/main/java/org/telegram/ui/SettingsActivity.java`
- **Batch-2 Power Features (Monet, Folders, Formatting, Media, Voice, QR, Bots, Backup)** (`batch2_appearance_chat_media_bots`, risk: `high`): shared files: `TMessagesProj/src/main/AndroidManifest.xml`, `TMessagesProj/src/main/java/org/telegram/messenger/DatabaseMigrationHelper.java`, `TMessagesProj/src/main/java/org/telegram/messenger/MediaController.java`, `TMessagesProj/src/main/java/org/telegram/messenger/MediaDataController.java`, `TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java`, `TMessagesProj/src/main/java/org/telegram/messenger/NotificationCenter.java`, `TMessagesProj/src/main/java/org/telegram/ui/ActionBar/Theme.java`, `TMessagesProj/src/main/java/org/telegram/ui/Adapters/DialogsAdapter.java`, `TMessagesProj/src/main/java/org/telegram/ui/Components/Bulletin.java`, `TMessagesProj/src/main/java/org/telegram/ui/Components/FilterTabsView.java`, `TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java`, `TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java`, `TMessagesProj/src/main/java/org/telegram/ui/MainTabsActivity.java`, `TMessagesProj/src/main/java/org/telegram/utils/recorder/audio/AudioCapture.java`
- **Custom BalalGram Corn Launcher Icon & Switcher** (`custom_balal_app_icon`, risk: `low`): shared files: `TMessagesProj/src/main/AndroidManifest.xml`, `TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java`, `TMessagesProj/src/main/res/values/strings.xml`
- **BalalGram In-App GitHub Updater** (`in_app_updater`, risk: `medium`): shared files: `TMessagesProj/src/main/AndroidManifest.xml`, `TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java`, `TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java`, `TMessagesProj/src/main/res/values/strings.xml`

## Conflicting Files & Manual Resolution Details

- No merge conflicts.
