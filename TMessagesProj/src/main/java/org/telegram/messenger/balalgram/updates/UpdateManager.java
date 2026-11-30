package org.telegram.messenger.balalgram.updates;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.Utilities;

import java.io.File;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Thread-safe singleton orchestrating BalalGram GitHub update checks, downloads,
 * cryptographic/certificate verification, process-death recovery, and install handoff.
 */
public final class UpdateManager {

    public enum UiState {
        IDLE,
        CHECKING,
        UP_TO_DATE,
        UPDATE_AVAILABLE,
        DOWNLOADING,
        READY_TO_INSTALL,
        ERROR
    }

    public interface Listener {
        void onUpdateStateChanged();
    }

    private static volatile UpdateManager instance;

    private final Context appContext;
    private final UpdatePreferences prefs;
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();

    private volatile UiState uiState = UiState.IDLE;
    private volatile UpdateChecker.CheckResult lastCheckResult;
    private volatile File verifiedApkFile;
    private volatile String lastActionError = "";
    private volatile long downloadedBytes = 0L;
    private volatile long totalBytes = 0L;
    private AtomicBoolean activeCancelFlag = new AtomicBoolean(false);
    private final Object workLock = new Object();
    private boolean checkingInProgress = false;
    private boolean downloadingInProgress = false;

    private UpdateManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = new UpdatePreferences(this.appContext);
        restoreStagedUpdateState();
    }

    public static UpdateManager getInstance(Context context) {
        if (instance == null) {
            synchronized (UpdateManager.class) {
                if (instance == null) {
                    instance = new UpdateManager(context);
                }
            }
        }
        return instance;
    }

    public void addListener(Listener l) {
        if (l != null && !listeners.contains(l)) {
            listeners.add(l);
        }
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    private void notifyListeners() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                for (Listener l : listeners) {
                    l.onUpdateStateChanged();
                }
            }
        });
    }

    public UpdatePreferences getPreferences() {
        return prefs;
    }

    public UiState getUiState() {
        return uiState;
    }

    public UpdateChecker.CheckResult getLastCheckResult() {
        return lastCheckResult;
    }

    public File getVerifiedApkFile() {
        return verifiedApkFile;
    }

    public String getLastActionError() {
        return lastActionError;
    }

    public long getDownloadedBytes() {
        return downloadedBytes;
    }

    public long getTotalBytes() {
        return totalBytes;
    }

    public void syncJobSchedule() {
        UpdateCheckJobService.syncSchedule(appContext, prefs);
    }

    private void restoreStagedUpdateState() {
        String path = prefs.getStagedApkPath();
        String manifestJson = prefs.getStagedManifestJson();
        if (TextUtils.isEmpty(path) || TextUtils.isEmpty(manifestJson)) {
            return;
        }
        File staged = new File(path);
        if (!staged.exists() || !staged.isFile()) {
            prefs.clearStagedUpdate();
            return;
        }
        UpdateChecker.CheckResult res = UpdateChecker.evaluateManifestJson(manifestJson, buildCheckConfig());
        if (res.status != UpdateChecker.Status.UPDATE_AVAILABLE || res.manifest == null || res.selectedAsset == null) {
            staged.delete();
            prefs.clearStagedUpdate();
            return;
        }
        UpdateVerifier.VerificationResult ver = UpdateVerifier.verifyDownloadedApk(
                staged,
                res.manifest,
                res.selectedAsset,
                appContext.getPackageName(),
                getInstalledVersionCode(),
                Build.VERSION.SDK_INT,
                UpdateVerifier.getInstalledAppCertSha256(appContext),
                BuildConfig.BALAL_UPDATE_SIGNING_CERT_SHA256,
                BuildConfig.BALAL_UPDATE_MANIFEST_KEYS_JSON,
                BuildConfig.BALAL_UPDATE_REQUIRE_SIGNATURE,
                UpdateVerifier.androidInspector(appContext)
        );
        if (ver.valid) {
            lastCheckResult = res;
            verifiedApkFile = staged;
            totalBytes = staged.length();
            downloadedBytes = staged.length();
            uiState = UiState.READY_TO_INSTALL;
        } else {
            prefs.clearStagedUpdate();
        }
    }

    public void checkAsync(final boolean forceRefresh) {
        synchronized (workLock) {
            if (checkingInProgress || downloadingInProgress) {
                return;
            }
            checkingInProgress = true;
            uiState = UiState.CHECKING;
            lastActionError = "";
        }
        notifyListeners();
        Utilities.globalQueue.postRunnable(new Runnable() {
            @Override
            public void run() {
                checkBlocking(forceRefresh, false);
            }
        });
    }

    public UpdateChecker.CheckResult checkBlocking(boolean forceRefresh, boolean fromBackgroundJob) {
        try {
            String channel = prefs.getChannel();
            GitHubReleaseProvider provider = new GitHubReleaseProvider(
                    BuildConfig.BALAL_UPDATE_REPO_OWNER,
                    BuildConfig.BALAL_UPDATE_REPO_NAME
            );
            GitHubReleaseProvider.FetchResult fetch = provider.fetchLatestManifest(channel, prefs, forceRefresh);
            UpdateChecker.CheckConfig cfg = buildCheckConfig();
            UpdateChecker.CheckResult result = UpdateChecker.evaluateFetch(fetch, cfg);

            // Handle 304 Not Modified without erasing previously known available update if any
            if (fetch.notModified && !TextUtils.isEmpty(prefs.getStagedManifestJson())) {
                UpdateChecker.CheckResult cached = UpdateChecker.evaluateManifestJson(prefs.getStagedManifestJson(), cfg);
                if (cached.status == UpdateChecker.Status.UPDATE_AVAILABLE) {
                    result = cached;
                }
            }

            long nowMs = System.currentTimeMillis();
            boolean isOkStatus = result.status == UpdateChecker.Status.UPDATE_AVAILABLE || result.status == UpdateChecker.Status.UP_TO_DATE;
            prefs.recordCheckOutcome(
                    nowMs,
                    result.networkReachable,
                    result.status.name(),
                    isOkStatus ? "" : result.detail,
                    result.manifest
            );
            lastCheckResult = result;

            if (result.status == UpdateChecker.Status.UPDATE_AVAILABLE && result.manifest != null && result.selectedAsset != null) {
                if (verifiedApkFile != null && verifiedApkFile.exists()
                        && prefs.getStagedApkVersionCode() == result.selectedAsset.versionCode
                        && prefs.getStagedApkSha256().equalsIgnoreCase(result.selectedAsset.sha256)) {
                    uiState = UiState.READY_TO_INSTALL;
                } else {
                    uiState = UiState.UPDATE_AVAILABLE;
                    if (!TextUtils.isEmpty(fetch.manifestJson)) {
                        prefs.saveStagedUpdate("", result.selectedAsset.sha256, result.selectedAsset.versionCode, fetch.manifestJson);
                    }
                }
                if (fromBackgroundJob) {
                    UpdateNotificationManager.notifyUpdateAvailable(appContext, prefs, result.manifest);
                }
            } else if (result.status == UpdateChecker.Status.UP_TO_DATE) {
                uiState = UiState.UP_TO_DATE;
            } else {
                uiState = UiState.ERROR;
                lastActionError = result.detail;
            }
            return result;
        } finally {
            synchronized (workLock) {
                checkingInProgress = false;
            }
            notifyListeners();
        }
    }

    public void downloadUpdateAsync() {
        final UpdateChecker.CheckResult check = lastCheckResult;
        if (check == null || check.manifest == null || check.selectedAsset == null) {
            return;
        }
        synchronized (workLock) {
            if (downloadingInProgress) {
                return;
            }
            downloadingInProgress = true;
            activeCancelFlag = new AtomicBoolean(false);
            downloadedBytes = 0L;
            totalBytes = check.selectedAsset.sizeBytes;
            lastActionError = "";
            uiState = UiState.DOWNLOADING;
        }
        notifyListeners();

        Utilities.globalQueue.postRunnable(new Runnable() {
            @Override
            public void run() {
                try {
                    File stagingDir = new File(appContext.getFilesDir(), "cache/balal_updates");
                    UpdateDownloader downloader = new UpdateDownloader();
                    UpdateDownloader.DownloadResult dl = downloader.download(
                            check.manifest,
                            check.selectedAsset,
                            stagingDir,
                            activeCancelFlag,
                            new UpdateDownloader.ProgressListener() {
                                private long lastUiUpdate = 0L;

                                @Override
                                public void onProgress(long dlBytes, long totBytes) {
                                    downloadedBytes = dlBytes;
                                    totalBytes = totBytes;
                                    long now = System.currentTimeMillis();
                                    if (now - lastUiUpdate > 150L || dlBytes == totBytes) {
                                        lastUiUpdate = now;
                                        notifyListeners();
                                    }
                                }
                            }
                    );
                    if (dl.error != UpdateDownloader.DownloadError.NONE) {
                        if (dl.error == UpdateDownloader.DownloadError.CANCELLED) {
                            uiState = UiState.UPDATE_AVAILABLE;
                            lastActionError = "";
                        } else {
                            uiState = UiState.ERROR;
                            lastActionError = dl.errorDetail;
                            prefs.setLastFailedVersionCode(check.selectedAsset.versionCode);
                        }
                        return;
                    }

                    UpdateVerifier.VerificationResult ver = UpdateVerifier.verifyDownloadedApk(
                            dl.apkFile,
                            check.manifest,
                            check.selectedAsset,
                            appContext.getPackageName(),
                            getInstalledVersionCode(),
                            Build.VERSION.SDK_INT,
                            UpdateVerifier.getInstalledAppCertSha256(appContext),
                            BuildConfig.BALAL_UPDATE_SIGNING_CERT_SHA256,
                            BuildConfig.BALAL_UPDATE_MANIFEST_KEYS_JSON,
                            BuildConfig.BALAL_UPDATE_REQUIRE_SIGNATURE,
                            UpdateVerifier.androidInspector(appContext)
                    );
                    if (!ver.valid) {
                        uiState = UiState.ERROR;
                        lastActionError = ver.detail;
                        verifiedApkFile = null;
                        prefs.clearStagedUpdate();
                        prefs.setLastFailedVersionCode(check.selectedAsset.versionCode);
                        return;
                    }

                    verifiedApkFile = dl.apkFile;
                    uiState = UiState.READY_TO_INSTALL;
                    prefs.saveStagedUpdate(
                            dl.apkFile.getAbsolutePath(),
                            dl.sha256,
                            check.selectedAsset.versionCode,
                            prefs.getStagedManifestJson()
                    );
                } finally {
                    synchronized (workLock) {
                        downloadingInProgress = false;
                    }
                    notifyListeners();
                }
            }
        });
    }

    public void cancelDownload() {
        activeCancelFlag.set(true);
    }

    public UpdateInstaller.HandoffOutcome installReadyApk(Context activityOrContext) {
        File apk = verifiedApkFile;
        UpdateChecker.CheckResult check = lastCheckResult;
        if (apk == null || !apk.exists() || check == null || check.manifest == null || check.selectedAsset == null) {
            return UpdateInstaller.HandoffOutcome.INVALID_FILE;
        }
        UpdateVerifier.VerificationResult ver = UpdateVerifier.verifyDownloadedApk(
                apk,
                check.manifest,
                check.selectedAsset,
                appContext.getPackageName(),
                getInstalledVersionCode(),
                Build.VERSION.SDK_INT,
                UpdateVerifier.getInstalledAppCertSha256(appContext),
                BuildConfig.BALAL_UPDATE_SIGNING_CERT_SHA256,
                BuildConfig.BALAL_UPDATE_MANIFEST_KEYS_JSON,
                BuildConfig.BALAL_UPDATE_REQUIRE_SIGNATURE,
                UpdateVerifier.androidInspector(appContext)
        );
        if (!ver.valid) {
            verifiedApkFile = null;
            prefs.clearStagedUpdate();
            uiState = UiState.ERROR;
            lastActionError = ver.detail;
            notifyListeners();
            return UpdateInstaller.HandoffOutcome.INVALID_FILE;
        }
        return UpdateInstaller.installVerifiedApk(activityOrContext, apk, UpdateInstaller.androidPlatform());
    }

    private UpdateChecker.CheckConfig buildCheckConfig() {
        return new UpdateChecker.CheckConfig(
                appContext.getPackageName(),
                getInstalledVersionCode(),
                Build.VERSION.SDK_INT,
                Build.SUPPORTED_ABIS,
                prefs.getChannel(),
                UpdateVerifier.getInstalledAppCertSha256(appContext),
                BuildConfig.BALAL_UPDATE_SIGNING_CERT_SHA256,
                BuildConfig.BALAL_UPDATE_MANIFEST_KEYS_JSON,
                BuildConfig.BALAL_UPDATE_REQUIRE_SIGNATURE,
                false,
                System.currentTimeMillis()
        );
    }

    @SuppressWarnings("deprecation")
    public int getInstalledVersionCode() {
        try {
            PackageInfo info = appContext.getPackageManager().getPackageInfo(appContext.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? (int) info.getLongVersionCode() : info.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    public String getInstalledVersionName() {
        try {
            PackageInfo info = appContext.getPackageManager().getPackageInfo(appContext.getPackageName(), 0);
            return info.versionName != null ? info.versionName : BuildConfig.BUILD_VERSION_STRING;
        } catch (Exception e) {
            return BuildConfig.BUILD_VERSION_STRING;
        }
    }
}
