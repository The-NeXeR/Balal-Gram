package org.telegram.messenger.balalgram.updates;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.telegram.messenger.BuildConfig;

/**
 * Persists BalalGram in-app updater preferences and diagnostic state.
 */
public final class UpdatePreferences {

    public static final String PREFS_NAME = "balal_updater";
    public static final String CHANNEL_STABLE = "stable";
    public static final String CHANNEL_BETA = "beta";

    private static final String KEY_CHANNEL = "channel";
    private static final String KEY_AUTO_CHECK = "auto_check_enabled";
    private static final String KEY_INTERVAL_HOURS = "check_interval_hours";
    private static final String KEY_AUTO_DOWNLOAD_WIFI = "auto_download_wifi_only";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_LAST_CHECK_TIME = "last_check_time_ms";
    private static final String KEY_LAST_SUCCESS_TIME = "last_success_time_ms";
    private static final String KEY_LAST_STATUS = "last_status";
    private static final String KEY_LAST_ERROR = "last_error";
    private static final String KEY_LAST_AVAILABLE_VERSION = "last_available_version";
    private static final String KEY_LAST_AVAILABLE_CODE = "last_available_code";
    private static final String KEY_LAST_RELEASE_NOTES = "last_release_notes";
    private static final String KEY_LAST_RELEASE_DATE = "last_release_date";
    private static final String KEY_ETAG = "releases_etag";
    private static final String KEY_RATE_LIMIT_RESET_MS = "rate_limit_reset_ms";
    private static final String KEY_LAST_NOTIFIED_VERSION_CODE = "last_notified_version_code";
    private static final String KEY_LAST_FAILED_VERSION_CODE = "last_failed_version_code";
    private static final String KEY_STAGED_APK_PATH = "staged_apk_path";
    private static final String KEY_STAGED_APK_SHA256 = "staged_apk_sha256";
    private static final String KEY_STAGED_APK_VERSION_CODE = "staged_apk_version_code";
    private static final String KEY_STAGED_MANIFEST_JSON = "staged_manifest_json";

    private final SharedPreferences prefs;

    public UpdatePreferences(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getDefaultChannel() {
        String override = BuildConfig.BALAL_UPDATE_CHANNEL_OVERRIDE;
        if (CHANNEL_STABLE.equals(override) || CHANNEL_BETA.equals(override)) {
            return override;
        }
        return BuildConfig.DEBUG_VERSION ? CHANNEL_BETA : CHANNEL_STABLE;
    }

    public String getChannel() {
        String val = prefs.getString(KEY_CHANNEL, "");
        if (CHANNEL_STABLE.equals(val) || CHANNEL_BETA.equals(val)) {
            return val;
        }
        return getDefaultChannel();
    }

    public void setChannel(String channel) {
        if (CHANNEL_STABLE.equals(channel) || CHANNEL_BETA.equals(channel)) {
            prefs.edit().putString(KEY_CHANNEL, channel).apply();
        }
    }

    public boolean isAutoCheckEnabled() {
        return prefs.getBoolean(KEY_AUTO_CHECK, true);
    }

    public void setAutoCheckEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_CHECK, enabled).apply();
    }

    public int getCheckIntervalHours() {
        int val = prefs.getInt(KEY_INTERVAL_HOURS, 24);
        return val > 0 ? val : 24;
    }

    public void setCheckIntervalHours(int hours) {
        if (hours > 0) {
            prefs.edit().putInt(KEY_INTERVAL_HOURS, hours).apply();
        }
    }

    public boolean isAutoDownloadWifiOnly() {
        return prefs.getBoolean(KEY_AUTO_DOWNLOAD_WIFI, true);
    }

    public void setAutoDownloadWifiOnly(boolean wifiOnly) {
        prefs.edit().putBoolean(KEY_AUTO_DOWNLOAD_WIFI, wifiOnly).apply();
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public long getLastCheckTimeMs() {
        return prefs.getLong(KEY_LAST_CHECK_TIME, 0L);
    }

    public long getLastSuccessTimeMs() {
        return prefs.getLong(KEY_LAST_SUCCESS_TIME, 0L);
    }

    public String getLastStatus() {
        return prefs.getString(KEY_LAST_STATUS, "");
    }

    public String getLastError() {
        return prefs.getString(KEY_LAST_ERROR, "");
    }

    public String getLastAvailableVersion() {
        return prefs.getString(KEY_LAST_AVAILABLE_VERSION, "");
    }

    public int getLastAvailableCode() {
        return prefs.getInt(KEY_LAST_AVAILABLE_CODE, 0);
    }

    public String getLastReleaseNotes() {
        return prefs.getString(KEY_LAST_RELEASE_NOTES, "");
    }

    public String getLastReleaseDate() {
        return prefs.getString(KEY_LAST_RELEASE_DATE, "");
    }

    public void recordCheckOutcome(long nowMs, boolean networkOk, String status, String error, UpdateManifest manifest) {
        SharedPreferences.Editor ed = prefs.edit()
                .putLong(KEY_LAST_CHECK_TIME, nowMs)
                .putString(KEY_LAST_STATUS, status != null ? status : "")
                .putString(KEY_LAST_ERROR, error != null ? error : "");
        if (networkOk) {
            ed.putLong(KEY_LAST_SUCCESS_TIME, nowMs);
        }
        if (manifest != null) {
            ed.putString(KEY_LAST_AVAILABLE_VERSION, manifest.versionName)
                    .putInt(KEY_LAST_AVAILABLE_CODE, manifest.versionCode)
                    .putString(KEY_LAST_RELEASE_NOTES, manifest.releaseNotes)
                    .putString(KEY_LAST_RELEASE_DATE, manifest.releaseDate);
        } else if (networkOk && TextUtils.isEmpty(error)) {
            ed.putString(KEY_LAST_AVAILABLE_VERSION, "")
                    .putInt(KEY_LAST_AVAILABLE_CODE, 0)
                    .putString(KEY_LAST_RELEASE_NOTES, "")
                    .putString(KEY_LAST_RELEASE_DATE, "");
        }
        ed.apply();
    }

    public String getEtag() {
        return prefs.getString(KEY_ETAG, "");
    }

    public void setEtag(String etag) {
        prefs.edit().putString(KEY_ETAG, etag != null ? etag : "").apply();
    }

    public long getRateLimitResetMs() {
        return prefs.getLong(KEY_RATE_LIMIT_RESET_MS, 0L);
    }

    public void setRateLimitResetMs(long resetMs) {
        prefs.edit().putLong(KEY_RATE_LIMIT_RESET_MS, resetMs).apply();
    }

    public int getLastNotifiedVersionCode() {
        return prefs.getInt(KEY_LAST_NOTIFIED_VERSION_CODE, 0);
    }

    public void setLastNotifiedVersionCode(int code) {
        prefs.edit().putInt(KEY_LAST_NOTIFIED_VERSION_CODE, code).apply();
    }

    public int getLastFailedVersionCode() {
        return prefs.getInt(KEY_LAST_FAILED_VERSION_CODE, 0);
    }

    public void setLastFailedVersionCode(int code) {
        prefs.edit().putInt(KEY_LAST_FAILED_VERSION_CODE, code).apply();
    }

    public void saveStagedUpdate(String path, String sha256, int versionCode, String manifestJson) {
        prefs.edit()
                .putString(KEY_STAGED_APK_PATH, path != null ? path : "")
                .putString(KEY_STAGED_APK_SHA256, sha256 != null ? sha256 : "")
                .putInt(KEY_STAGED_APK_VERSION_CODE, versionCode)
                .putString(KEY_STAGED_MANIFEST_JSON, manifestJson != null ? manifestJson : "")
                .apply();
    }

    public void clearStagedUpdate() {
        prefs.edit()
                .remove(KEY_STAGED_APK_PATH)
                .remove(KEY_STAGED_APK_SHA256)
                .remove(KEY_STAGED_APK_VERSION_CODE)
                .remove(KEY_STAGED_MANIFEST_JSON)
                .apply();
    }

    public String getStagedApkPath() {
        return prefs.getString(KEY_STAGED_APK_PATH, "");
    }

    public String getStagedApkSha256() {
        return prefs.getString(KEY_STAGED_APK_SHA256, "");
    }

    public int getStagedApkVersionCode() {
        return prefs.getInt(KEY_STAGED_APK_VERSION_CODE, 0);
    }

    public String getStagedManifestJson() {
        return prefs.getString(KEY_STAGED_MANIFEST_JSON, "");
    }
}
