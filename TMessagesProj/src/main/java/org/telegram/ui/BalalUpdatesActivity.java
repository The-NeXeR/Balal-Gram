package org.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.balalgram.updates.Ed25519Verifier;
import org.telegram.messenger.balalgram.updates.UpdateChecker;
import org.telegram.messenger.balalgram.updates.UpdateInstaller;
import org.telegram.messenger.balalgram.updates.UpdateManager;
import org.telegram.messenger.balalgram.updates.UpdateManifest;
import org.telegram.messenger.balalgram.updates.UpdatePreferences;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.NotificationsCheckCell;
import org.telegram.ui.Cells.RadioColorCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Settings screen for checking, downloading, verifying, and installing BalalGram updates
 * from BalalGram's GitHub Releases (never directly from upstream Telegram).
 */
public class BalalUpdatesActivity extends BaseFragment implements UpdateManager.Listener {

    private static final int ID_CHECK_NOW = 1;
    private static final int ID_STATUS_INFO = 2;
    private static final int ID_RELEASE_NOTES = 3;
    private static final int ID_DOWNLOAD = 4;
    private static final int ID_CANCEL_DOWNLOAD = 5;
    private static final int ID_INSTALL = 6;
    private static final int ID_CHANNEL = 7;
    private static final int ID_AUTO_CHECK = 8;
    private static final int ID_CHECK_INTERVAL = 9;
    private static final int ID_WIFI_ONLY = 10;
    private static final int ID_NOTIFICATIONS = 11;
    private static final int ID_CURRENT_VERSION = 12;
    private static final int ID_LAST_CHECK = 13;
    private static final int ID_SECURITY_POLICY = 14;

    private UniversalRecyclerView listView;
    private UpdateManager updateManager;

    @Override
    public boolean onFragmentCreate() {
        updateManager = UpdateManager.getInstance(ApplicationLoader.applicationContext);
        updateManager.addListener(this);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        if (updateManager != null) {
            updateManager.removeListener(this);
        }
        super.onFragmentDestroy();
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString(R.string.BalalUpdatesTitle));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = frameLayout;

        listView = new UniversalRecyclerView(this, this::fillItems, this::onClick, null);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateList();
    }

    @Override
    public void onUpdateStateChanged() {
        updateList();
    }

    private void updateList() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(false);
        }
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        UpdatePreferences prefs = updateManager.getPreferences();
        UpdateManager.UiState state = updateManager.getUiState();
        UpdateChecker.CheckResult lastCheck = updateManager.getLastCheckResult();

        items.add(UItem.asHeader(LocaleController.getString(R.string.BalalUpdatesTitle)));
        String installedLabel = updateManager.getInstalledVersionName() + " (" + updateManager.getInstalledVersionCode() + ")";
        items.add(UItem.asSettingsCell(ID_CURRENT_VERSION, LocaleController.getString(R.string.BalalCurrentVersion), installedLabel).setEnabled(false));
        items.add(UItem.asSettingsCell(ID_CHANNEL, LocaleController.getString(R.string.BalalUpdateChannel), getChannelDisplayName(prefs.getChannel())));

        if (state == UpdateManager.UiState.CHECKING) {
            items.add(UItem.asButton(ID_CHECK_NOW, LocaleController.getString(R.string.BalalUpdateChecking)).setEnabled(false));
        } else {
            items.add(UItem.asButton(ID_CHECK_NOW, LocaleController.getString(R.string.CheckForUpdates)));
        }

        if (state == UpdateManager.UiState.UP_TO_DATE) {
            items.add(UItem.asSettingsCell(ID_STATUS_INFO, LocaleController.getString(R.string.BalalUpdateStatus), LocaleController.getString(R.string.YourVersionIsLatest)));
        } else if (state == UpdateManager.UiState.ERROR) {
            String errText = formatCheckError(lastCheck, updateManager.getLastActionError());
            items.add(UItem.asSettingsCell(ID_STATUS_INFO, LocaleController.getString(R.string.BalalUpdateErrorTitle), errText));
        } else if (lastCheck != null && lastCheck.manifest != null && lastCheck.selectedAsset != null
                && (state == UpdateManager.UiState.UPDATE_AVAILABLE
                || state == UpdateManager.UiState.DOWNLOADING
                || state == UpdateManager.UiState.READY_TO_INSTALL)) {
            UpdateManifest manifest = lastCheck.manifest;
            UpdateManifest.UpdateAsset asset = lastCheck.selectedAsset;
            String availText = manifest.versionName + " (" + AndroidUtilities.formatFileSize(asset.sizeBytes) + ")";
            items.add(UItem.asSettingsCell(ID_STATUS_INFO, LocaleController.getString(R.string.BalalUpdateAvailableTitle), availText));
            items.add(UItem.asSettingsCell(ID_RELEASE_NOTES, LocaleController.getString(R.string.BalalUpdateReleaseNotes), manifest.releaseDate));

            if (state == UpdateManager.UiState.DOWNLOADING) {
                long dl = updateManager.getDownloadedBytes();
                long tot = Math.max(1L, updateManager.getTotalBytes());
                int pct = (int) Math.min(100L, (dl * 100L) / tot);
                items.add(UItem.asButton(ID_CANCEL_DOWNLOAD,
                        LocaleController.getString(R.string.BalalUpdateCancelDownload) + " (" + pct + "% — "
                                + AndroidUtilities.formatFileSize(dl) + " / " + AndroidUtilities.formatFileSize(tot) + ")"));
            } else if (state == UpdateManager.UiState.READY_TO_INSTALL) {
                items.add(UItem.asButton(ID_INSTALL, LocaleController.getString(R.string.BalalUpdateInstall)));
            } else {
                items.add(UItem.asButton(ID_DOWNLOAD, LocaleController.getString(R.string.BalalUpdateDownload)));
            }
        }
        items.add(UItem.asShadow(LocaleController.getString(R.string.BalalUpdatesSourceInfo)));

        items.add(UItem.asHeader(LocaleController.getString(R.string.BalalUpdateAutoSettings)));
        items.add(UItem.asButtonCheck(ID_AUTO_CHECK, LocaleController.getString(R.string.BalalUpdateAutoCheck), LocaleController.getString(R.string.BalalUpdateAutoCheckInfo))
                .setChecked(prefs.isAutoCheckEnabled()));
        items.add(UItem.asSettingsCell(ID_CHECK_INTERVAL, LocaleController.getString(R.string.BalalUpdateCheckInterval), getIntervalDisplayText(prefs.getCheckIntervalHours()))
                .setEnabled(prefs.isAutoCheckEnabled()));
        items.add(UItem.asButtonCheck(ID_WIFI_ONLY, LocaleController.getString(R.string.BalalUpdateWifiOnly), LocaleController.getString(R.string.BalalUpdateWifiOnlyInfo))
                .setChecked(prefs.isAutoDownloadWifiOnly()));
        items.add(UItem.asButtonCheck(ID_NOTIFICATIONS, LocaleController.getString(R.string.BalalUpdateNotifications), LocaleController.getString(R.string.BalalUpdateNotificationsInfo))
                .setChecked(prefs.isNotificationsEnabled()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(LocaleController.getString(R.string.BalalUpdateDiagnostics)));
        String lastCheckStr = prefs.getLastCheckTimeMs() > 0L
                ? DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.getDefault()).format(new Date(prefs.getLastCheckTimeMs()))
                : LocaleController.getString(R.string.BalalUpdateNeverChecked);
        items.add(UItem.asSettingsCell(ID_LAST_CHECK, LocaleController.getString(R.string.BalalUpdateLastCheck), lastCheckStr).setEnabled(false));
        String secPolicy = Ed25519Verifier.hasAnyKey(BuildConfig.BALAL_UPDATE_MANIFEST_KEYS_JSON) || BuildConfig.BALAL_UPDATE_REQUIRE_SIGNATURE
                ? "Ed25519 + SHA-256 + Cert Pin"
                : "HTTPS + SHA-256 + Cert Pin";
        items.add(UItem.asSettingsCell(ID_SECURITY_POLICY, LocaleController.getString(R.string.BalalUpdateVerification), secPolicy).setEnabled(false));
        items.add(UItem.asShadow(null));
    }

    private void onClick(UItem item, View view, int position, float x, float y) {
        UpdatePreferences prefs = updateManager.getPreferences();
        switch (item.id) {
            case ID_CHECK_NOW:
                updateManager.checkAsync(true);
                break;
            case ID_RELEASE_NOTES:
                showReleaseNotesDialog();
                break;
            case ID_DOWNLOAD:
                updateManager.downloadUpdateAsync();
                break;
            case ID_CANCEL_DOWNLOAD:
                updateManager.cancelDownload();
                break;
            case ID_INSTALL:
                handleInstallClick();
                break;
            case ID_CHANNEL:
                showChannelDialog();
                break;
            case ID_AUTO_CHECK: {
                boolean val = !item.checked;
                prefs.setAutoCheckEnabled(val);
                item.checked = val;
                setCellChecked(view, val);
                updateManager.syncJobSchedule();
                updateList();
                break;
            }
            case ID_CHECK_INTERVAL:
                showIntervalDialog();
                break;
            case ID_WIFI_ONLY: {
                boolean val = !item.checked;
                prefs.setAutoDownloadWifiOnly(val);
                item.checked = val;
                setCellChecked(view, val);
                updateManager.syncJobSchedule();
                break;
            }
            case ID_NOTIFICATIONS: {
                boolean val = !item.checked;
                prefs.setNotificationsEnabled(val);
                item.checked = val;
                setCellChecked(view, val);
                break;
            }
            case ID_STATUS_INFO:
                if (updateManager.getUiState() == UpdateManager.UiState.ERROR) {
                    showErrorDetailDialog(formatCheckError(updateManager.getLastCheckResult(), updateManager.getLastActionError()));
                }
                break;
        }
    }

    private void handleInstallClick() {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        UpdateInstaller.HandoffOutcome outcome = updateManager.installReadyApk(activity);
        if (outcome == UpdateInstaller.HandoffOutcome.NEEDS_UNKNOWN_SOURCES_PERMISSION) {
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            builder.setTitle(LocaleController.getString(R.string.BalalUpdatePermissionTitle));
            builder.setMessage(LocaleController.getString(R.string.BalalUpdatePermissionText));
            builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
            builder.setPositiveButton(LocaleController.getString(R.string.Settings), (d, w) -> {
                Intent intent = UpdateInstaller.buildUnknownSourcesSettingsIntent(activity);
                if (intent != null) {
                    activity.startActivity(intent);
                }
            });
            showDialog(builder.create());
        } else if (outcome == UpdateInstaller.HandoffOutcome.INVALID_FILE || outcome == UpdateInstaller.HandoffOutcome.ERROR) {
            BulletinFactory.of(this).createErrorBulletin(LocaleController.getString(R.string.BalalUpdateInstallFailed)).show();
        }
    }

    private void showReleaseNotesDialog() {
        Activity activity = getParentActivity();
        UpdateChecker.CheckResult check = updateManager.getLastCheckResult();
        if (activity == null || check == null || check.manifest == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("BalalGram " + check.manifest.versionName);

        ScrollView scroll = new ScrollView(activity);
        TextView tv = new TextView(activity);
        tv.setTextSize(14);
        tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tv.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(12));
        tv.setText(TextUtils.isEmpty(check.manifest.releaseNotes) ? check.manifest.releaseDate : check.manifest.releaseNotes);
        scroll.addView(tv);
        builder.setView(scroll);
        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        showDialog(builder.create());
    }

    private void showErrorDetailDialog(String detail) {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(LocaleController.getString(R.string.BalalUpdateErrorTitle));
        builder.setMessage(detail);
        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        showDialog(builder.create());
    }

    private void showChannelDialog() {
        final String[] labels = {
                LocaleController.getString(R.string.BalalUpdateChannelStable),
                LocaleController.getString(R.string.BalalUpdateChannelBeta)
        };
        final String[] values = {
                UpdatePreferences.CHANNEL_STABLE,
                UpdatePreferences.CHANNEL_BETA
        };
        UpdatePreferences prefs = updateManager.getPreferences();
        int selected = UpdatePreferences.CHANNEL_BETA.equals(prefs.getChannel()) ? 1 : 0;
        showRadioDialog(LocaleController.getString(R.string.BalalUpdateChannel), labels, selected, index -> {
            prefs.setChannel(values[index]);
            prefs.setEtag("");
            updateList();
        });
    }

    private void showIntervalDialog() {
        final int[] hours = {6, 12, 24, 72};
        String[] labels = new String[hours.length];
        UpdatePreferences prefs = updateManager.getPreferences();
        int cur = prefs.getCheckIntervalHours();
        int selected = 2;
        for (int i = 0; i < hours.length; i++) {
            labels[i] = getIntervalDisplayText(hours[i]);
            if (hours[i] == cur) {
                selected = i;
            }
        }
        showRadioDialog(LocaleController.getString(R.string.BalalUpdateCheckInterval), labels, selected, index -> {
            prefs.setCheckIntervalHours(hours[index]);
            updateManager.syncJobSchedule();
            updateList();
        });
    }

    private void showRadioDialog(CharSequence title, String[] options, int selectedIndex, Utilities.Callback<Integer> onSelected) {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(title);

        for (int i = 0; i < options.length; i++) {
            RadioColorCell cell = new RadioColorCell(activity);
            cell.setPadding(AndroidUtilities.dp(4), 0, AndroidUtilities.dp(4), 0);
            cell.setTag(i);
            cell.setCheckColor(Theme.getColor(Theme.key_radioBackground), Theme.getColor(Theme.key_dialogRadioBackgroundChecked));
            cell.setTextAndValue(options[i], selectedIndex == i);
            cell.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_listSelector), Theme.RIPPLE_MASK_ALL));
            linearLayout.addView(cell);
            cell.setOnClickListener(v -> {
                onSelected.run((Integer) v.getTag());
                builder.getDismissRunnable().run();
            });
        }
        builder.setView(linearLayout);
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        builder.show();
    }

    private static void setCellChecked(View view, boolean checked) {
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(checked);
        } else if (view instanceof NotificationsCheckCell) {
            ((NotificationsCheckCell) view).setChecked(checked);
        }
    }

    private static String getChannelDisplayName(String channel) {
        return UpdatePreferences.CHANNEL_BETA.equals(channel)
                ? LocaleController.getString(R.string.BalalUpdateChannelBeta)
                : LocaleController.getString(R.string.BalalUpdateChannelStable);
    }

    private static String getIntervalDisplayText(int hours) {
        if (hours == 6) return "6 h";
        if (hours == 12) return "12 h";
        if (hours == 72) return "72 h";
        return "24 h";
    }

    private static String formatCheckError(UpdateChecker.CheckResult check, String actionError) {
        if (!TextUtils.isEmpty(actionError)) {
            return actionError;
        }
        if (check == null) {
            return LocaleController.getString(R.string.BalalUpdateErrorGeneric);
        }
        switch (check.status) {
            case NO_INTERNET:
                return LocaleController.getString(R.string.BalalUpdateErrorNoInternet);
            case RATE_LIMITED:
                return LocaleController.getString(R.string.BalalUpdateErrorRateLimit);
            case NO_RELEASE_PUBLISHED:
                return LocaleController.getString(R.string.BalalUpdateErrorNoRelease);
            case SIGNATURE_INVALID:
            case SIGNATURE_MISMATCH:
                return LocaleController.getString(R.string.BalalUpdateErrorSignature);
            case UNSUPPORTED_ABI:
            case UNSUPPORTED_SDK:
            case INCOMPATIBLE_UPGRADE:
                return LocaleController.getString(R.string.BalalUpdateErrorIncompatible);
            case INVALID_METADATA:
            case GITHUB_UNAVAILABLE:
            default:
                return TextUtils.isEmpty(check.detail)
                        ? LocaleController.getString(R.string.BalalUpdateErrorGeneric)
                        : check.detail;
        }
    }
}
