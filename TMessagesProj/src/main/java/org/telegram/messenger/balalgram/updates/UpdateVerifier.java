package org.telegram.messenger.balalgram.updates;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.text.TextUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Verifies downloaded APK integrity, package identity, version monotonicity, and signing certificate.
 */
public final class UpdateVerifier {

    public static final class ApkMetadata {
        public final String packageName;
        public final int versionCode;
        public final int minSdkVersion;
        public final List<String> signingCertSha256List;

        public ApkMetadata(String packageName, int versionCode, int minSdkVersion, List<String> signingCertSha256List) {
            this.packageName = packageName != null ? packageName : "";
            this.versionCode = versionCode;
            this.minSdkVersion = minSdkVersion;
            this.signingCertSha256List = signingCertSha256List;
        }
    }

    public interface ApkInspector {
        ApkMetadata inspect(File apkFile);
    }

    public enum VerifyError {
        NONE,
        MISSING_FILE,
        SIZE_MISMATCH,
        CHECKSUM_MISMATCH,
        CORRUPT_APK,
        MANIFEST_SIGNATURE_INVALID,
        PACKAGE_MISMATCH,
        DOWNGRADE_BLOCKED,
        VERSION_MISMATCH,
        SDK_UNSUPPORTED,
        CERT_MISMATCH
    }

    public static final class VerificationResult {
        public final boolean valid;
        public final VerifyError error;
        public final String detail;

        private VerificationResult(boolean valid, VerifyError error, String detail) {
            this.valid = valid;
            this.error = error;
            this.detail = detail != null ? detail : "";
        }

        public static VerificationResult ok() {
            return new VerificationResult(true, VerifyError.NONE, "Verified");
        }

        public static VerificationResult fail(VerifyError err, String detail) {
            return new VerificationResult(false, err, detail);
        }
    }

    private UpdateVerifier() {
    }

    public static VerificationResult verifyDownloadedApk(
            File apkFile,
            UpdateManifest manifest,
            UpdateManifest.UpdateAsset asset,
            String installedPackageName,
            int installedVersionCode,
            int deviceSdkInt,
            String installedCertSha256,
            String pinnedCertSha256,
            String keyringJson,
            boolean requireManifestSignature,
            ApkInspector inspector) {
        if (apkFile == null || !apkFile.exists() || !apkFile.isFile()) {
            return VerificationResult.fail(VerifyError.MISSING_FILE, "Update APK file not found");
        }

        boolean hasKeys = Ed25519Verifier.hasAnyKey(keyringJson);
        if (requireManifestSignature || hasKeys) {
            if (!Ed25519Verifier.verifyFromKeyring(keyringJson, manifest.keyId, manifest.toCanonicalPayloadBytes(), manifest.signature)) {
                deleteQuietly(apkFile);
                return VerificationResult.fail(VerifyError.MANIFEST_SIGNATURE_INVALID, "Manifest Ed25519 signature invalid");
            }
        }

        if (asset.sizeBytes > 0 && apkFile.length() != asset.sizeBytes) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.SIZE_MISMATCH, "APK file size mismatch");
        }

        String actualSha = sha256File(apkFile);
        if (!asset.sha256.equalsIgnoreCase(actualSha)) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.CHECKSUM_MISMATCH, "APK SHA-256 mismatch");
        }

        if (!isValidApkZip(apkFile)) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.CORRUPT_APK, "Downloaded file is not a valid APK archive");
        }

        ApkMetadata meta = inspector.inspect(apkFile);
        if (meta == null) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.CORRUPT_APK, "Android failed to parse downloaded APK");
        }
        if (!installedPackageName.equals(meta.packageName)) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.PACKAGE_MISMATCH, "APK package name mismatch: " + meta.packageName);
        }
        if (meta.versionCode != asset.versionCode) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.VERSION_MISMATCH, "APK versionCode does not match manifest");
        }
        if (meta.versionCode <= installedVersionCode) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.DOWNGRADE_BLOCKED, "Version downgrade rejected");
        }
        if (meta.minSdkVersion > deviceSdkInt) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.SDK_UNSUPPORTED, "APK requires newer Android SDK " + meta.minSdkVersion);
        }

        String expectedManifestCert = manifest.signingCertSha256.toLowerCase(Locale.US);
        if (meta.signingCertSha256List == null || meta.signingCertSha256List.isEmpty()) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.CERT_MISMATCH, "Downloaded APK carries no signing certificate");
        }
        boolean matchedManifestCert = false;
        boolean matchedInstalledCert = TextUtils.isEmpty(installedCertSha256);
        boolean matchedPinnedCert = TextUtils.isEmpty(pinnedCertSha256);
        String pinnedLower = pinnedCertSha256 != null ? pinnedCertSha256.toLowerCase(Locale.US) : "";
        String installedLower = installedCertSha256 != null ? installedCertSha256.toLowerCase(Locale.US) : "";

        for (String cert : meta.signingCertSha256List) {
            String c = cert != null ? cert.toLowerCase(Locale.US) : "";
            if (expectedManifestCert.equals(c)) {
                matchedManifestCert = true;
            }
            if (!installedLower.isEmpty() && installedLower.equals(c)) {
                matchedInstalledCert = true;
            }
            if (!pinnedLower.isEmpty() && pinnedLower.equals(c)) {
                matchedPinnedCert = true;
            }
        }
        if (!matchedManifestCert || !matchedInstalledCert || !matchedPinnedCert) {
            deleteQuietly(apkFile);
            return VerificationResult.fail(VerifyError.CERT_MISMATCH, "APK signing certificate mismatch");
        }

        return VerificationResult.ok();
    }

    public static ApkInspector androidInspector(final Context context) {
        return new ApkInspector() {
            @Override
            @SuppressWarnings("deprecation")
            public ApkMetadata inspect(File apkFile) {
                try {
                    PackageManager pm = context.getPackageManager();
                    int flags = Build.VERSION.SDK_INT >= 28
                            ? PackageManager.GET_SIGNING_CERTIFICATES
                            : PackageManager.GET_SIGNATURES;
                    PackageInfo info = pm.getPackageArchiveInfo(apkFile.getAbsolutePath(), flags);
                    if (info == null) {
                        return null;
                    }
                    int vc = Build.VERSION.SDK_INT >= 28 ? (int) info.getLongVersionCode() : info.versionCode;
                    int minSdk = Build.VERSION.SDK_INT >= 24 && info.applicationInfo != null ? info.applicationInfo.minSdkVersion : 23;
                    List<String> certs = extractCertDigests(info);
                    return new ApkMetadata(info.packageName, vc, minSdk, certs);
                } catch (Exception e) {
                    return null;
                }
            }
        };
    }

    @SuppressWarnings("deprecation")
    public static String getInstalledAppCertSha256(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            int flags = Build.VERSION.SDK_INT >= 28
                    ? PackageManager.GET_SIGNING_CERTIFICATES
                    : PackageManager.GET_SIGNATURES;
            PackageInfo info = pm.getPackageInfo(context.getPackageName(), flags);
            List<String> digests = extractCertDigests(info);
            return digests.isEmpty() ? "" : digests.get(0);
        } catch (Exception e) {
            return "";
        }
    }

    @SuppressWarnings("deprecation")
    private static List<String> extractCertDigests(PackageInfo info) {
        List<String> out = new ArrayList<>();
        if (info == null) {
            return out;
        }
        Signature[] sigs = null;
        if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
            sigs = info.signingInfo.hasMultipleSigners()
                    ? info.signingInfo.getApkContentsSigners()
                    : info.signingInfo.getSigningCertificateHistory();
        }
        if ((sigs == null || sigs.length == 0) && info.signatures != null) {
            sigs = info.signatures;
        }
        if (sigs != null) {
            for (Signature sig : sigs) {
                if (sig != null) {
                    out.add(UpdateManifest.sha256Hex(sig.toByteArray()));
                }
            }
        }
        return out;
    }

    private static boolean isValidApkZip(File file) {
        try (ZipFile zf = new ZipFile(file)) {
            ZipEntry manifest = zf.getEntry("AndroidManifest.xml");
            return manifest != null;
        } catch (Exception e) {
            return false;
        }
    }

    public static String sha256File(File file) {
        try (InputStream in = new FileInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[16384];
            int read;
            while ((read = in.read(buf)) != -1) {
                md.update(buf, 0, read);
            }
            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return hex.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            file.delete();
        }
    }
}
