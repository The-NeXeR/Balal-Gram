package org.telegram.messenger.balalgram.updates;

import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Evaluates fetched update metadata against the currently installed BalalGram build.
 */
public final class UpdateChecker {

    public enum Status {
        UPDATE_AVAILABLE,
        UP_TO_DATE,
        NO_INTERNET,
        GITHUB_UNAVAILABLE,
        RATE_LIMITED,
        NO_RELEASE_PUBLISHED,
        INVALID_METADATA,
        SIGNATURE_INVALID,
        RELEASE_WITHDRAWN,
        RELEASE_EXPIRED,
        PACKAGE_MISMATCH,
        CHANNEL_MISMATCH,
        SIGNATURE_MISMATCH,
        UNSUPPORTED_ABI,
        UNSUPPORTED_SDK,
        INCOMPATIBLE_UPGRADE
    }

    public static final class CheckConfig {
        public final String installedPackage;
        public final int installedVersionCode;
        public final int deviceSdkInt;
        public final String[] supportedAbis;
        public final String expectedChannel;
        public final String installedCertSha256;
        public final String pinnedCertSha256;
        public final String keyringJson;
        public final boolean requireManifestSignature;
        public final boolean allowLoopbackHttpForTests;
        public final long nowEpochMs;

        public CheckConfig(
                String installedPackage,
                int installedVersionCode,
                int deviceSdkInt,
                String[] supportedAbis,
                String expectedChannel,
                String installedCertSha256,
                String pinnedCertSha256,
                String keyringJson,
                boolean requireManifestSignature,
                boolean allowLoopbackHttpForTests,
                long nowEpochMs) {
            this.installedPackage = installedPackage;
            this.installedVersionCode = installedVersionCode;
            this.deviceSdkInt = deviceSdkInt;
            this.supportedAbis = supportedAbis;
            this.expectedChannel = expectedChannel;
            this.installedCertSha256 = installedCertSha256 != null ? installedCertSha256.toLowerCase(Locale.US) : "";
            this.pinnedCertSha256 = pinnedCertSha256 != null ? pinnedCertSha256.toLowerCase(Locale.US) : "";
            this.keyringJson = keyringJson != null ? keyringJson : "{}";
            this.requireManifestSignature = requireManifestSignature;
            this.allowLoopbackHttpForTests = allowLoopbackHttpForTests;
            this.nowEpochMs = nowEpochMs;
        }
    }

    public static final class CheckResult {
        public final Status status;
        public final String detail;
        public final UpdateManifest manifest;
        public final UpdateManifest.UpdateAsset selectedAsset;
        public final boolean networkReachable;

        private CheckResult(Status status, String detail, UpdateManifest manifest, UpdateManifest.UpdateAsset asset, boolean networkReachable) {
            this.status = status;
            this.detail = detail != null ? detail : "";
            this.manifest = manifest;
            this.selectedAsset = asset;
            this.networkReachable = networkReachable;
        }

        public static CheckResult of(Status status, String detail, UpdateManifest manifest, UpdateManifest.UpdateAsset asset, boolean networkReachable) {
            return new CheckResult(status, detail, manifest, asset, networkReachable);
        }
    }

    private UpdateChecker() {
    }

    public static CheckResult evaluateFetch(GitHubReleaseProvider.FetchResult fetch, CheckConfig cfg) {
        if (fetch.error == GitHubReleaseProvider.FetchError.NO_INTERNET) {
            return CheckResult.of(Status.NO_INTERNET, fetch.errorDetail, null, null, false);
        }
        if (fetch.error == GitHubReleaseProvider.FetchError.GITHUB_UNAVAILABLE) {
            return CheckResult.of(Status.GITHUB_UNAVAILABLE, fetch.errorDetail, null, null, false);
        }
        if (fetch.error == GitHubReleaseProvider.FetchError.RATE_LIMITED) {
            return CheckResult.of(Status.RATE_LIMITED, fetch.errorDetail, null, null, true);
        }
        if (fetch.error == GitHubReleaseProvider.FetchError.NO_RELEASE_PUBLISHED) {
            return CheckResult.of(Status.NO_RELEASE_PUBLISHED, fetch.errorDetail, null, null, true);
        }
        if (fetch.error == GitHubReleaseProvider.FetchError.INVALID_METADATA) {
            return CheckResult.of(Status.INVALID_METADATA, fetch.errorDetail, null, null, true);
        }
        if (fetch.notModified) {
            return CheckResult.of(Status.UP_TO_DATE, "Not modified", null, null, true);
        }
        return evaluateManifestJson(fetch.manifestJson, cfg);
    }

    public static CheckResult evaluateManifestJson(String manifestJson, CheckConfig cfg) {
        UpdateManifest manifest;
        try {
            manifest = UpdateManifestParser.parse(manifestJson, cfg.allowLoopbackHttpForTests);
        } catch (UpdateManifestParser.ParseException e) {
            return CheckResult.of(Status.INVALID_METADATA, e.getMessage(), null, null, true);
        }

        boolean hasKeys = Ed25519Verifier.hasAnyKey(cfg.keyringJson);
        if (cfg.requireManifestSignature || hasKeys) {
            boolean verified = Ed25519Verifier.verifyFromKeyring(
                    cfg.keyringJson,
                    manifest.keyId,
                    manifest.toCanonicalPayloadBytes(),
                    manifest.signature
            );
            if (!verified) {
                return CheckResult.of(Status.SIGNATURE_INVALID, "Manifest Ed25519 signature verification failed", null, null, true);
            }
        }

        if (!cfg.expectedChannel.equals(manifest.channel)) {
            return CheckResult.of(Status.CHANNEL_MISMATCH, "Manifest channel mismatch: " + manifest.channel, manifest, null, true);
        }
        if (!cfg.installedPackage.equals(manifest.applicationId)) {
            return CheckResult.of(Status.PACKAGE_MISMATCH, "Package mismatch: " + manifest.applicationId, manifest, null, true);
        }
        if (manifest.withdrawn) {
            String note = TextUtils.isEmpty(manifest.supersededBy) ? "Release withdrawn" : ("Withdrawn; superseded by " + manifest.supersededBy);
            return CheckResult.of(Status.RELEASE_WITHDRAWN, note, manifest, null, true);
        }
        if (!TextUtils.isEmpty(manifest.expiresAt)) {
            long expMs = parseIso8601UtcMs(manifest.expiresAt);
            if (expMs <= 0 || cfg.nowEpochMs >= expMs) {
                return CheckResult.of(Status.RELEASE_EXPIRED, "Release manifest expired", manifest, null, true);
            }
        }
        if (!TextUtils.isEmpty(cfg.pinnedCertSha256) && !cfg.pinnedCertSha256.equals(manifest.signingCertSha256)) {
            return CheckResult.of(Status.SIGNATURE_MISMATCH, "Manifest signing cert does not match pinned key", manifest, null, true);
        }
        if (!TextUtils.isEmpty(cfg.installedCertSha256) && !cfg.installedCertSha256.equals(manifest.signingCertSha256)) {
            return CheckResult.of(Status.SIGNATURE_MISMATCH, "Manifest signing cert does not match installed app", manifest, null, true);
        }
        if (cfg.installedVersionCode < manifest.minSupportedVersionCode) {
            return CheckResult.of(Status.INCOMPATIBLE_UPGRADE, "Installed versionCode below minimum supported " + manifest.minSupportedVersionCode, manifest, null, true);
        }

        UpdateManifest.UpdateAsset asset = manifest.selectAssetForAbis(cfg.supportedAbis);
        if (asset == null) {
            return CheckResult.of(Status.UNSUPPORTED_ABI, "No APK asset compatible with device ABIs", manifest, null, true);
        }
        if (asset.minAndroidSdk > cfg.deviceSdkInt) {
            return CheckResult.of(Status.UNSUPPORTED_SDK, "Requires Android API " + asset.minAndroidSdk, manifest, asset, true);
        }
        if (asset.versionCode <= cfg.installedVersionCode) {
            return CheckResult.of(Status.UP_TO_DATE, "Installed version is latest or newer", manifest, asset, true);
        }
        return CheckResult.of(Status.UPDATE_AVAILABLE, "Update available: " + manifest.versionName, manifest, asset, true);
    }

    public static long parseIso8601UtcMs(String raw) {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            fmt.setLenient(false);
            Date d = fmt.parse(raw.trim());
            return d != null ? d.getTime() : -1L;
        } catch (Exception e) {
            return -1L;
        }
    }
}
