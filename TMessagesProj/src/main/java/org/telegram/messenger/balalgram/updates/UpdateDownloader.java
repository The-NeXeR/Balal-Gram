package org.telegram.messenger.balalgram.updates;

import android.os.StatFs;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Downloads update APK assets safely into an app-private staging directory with
 * disk space checks, SHA-256 verification, and cancellation support.
 */
public final class UpdateDownloader {

    public enum DownloadError {
        NONE,
        CANCELLED,
        INSUFFICIENT_STORAGE,
        NO_INTERNET,
        DOWNLOAD_FAILED,
        SIZE_MISMATCH,
        CHECKSUM_MISMATCH
    }

    public interface ProgressListener {
        void onProgress(long downloadedBytes, long totalBytes);
    }

    public static final class DownloadResult {
        public final DownloadError error;
        public final String errorDetail;
        public final File apkFile;
        public final String sha256;

        private DownloadResult(DownloadError error, String detail, File apkFile, String sha256) {
            this.error = error;
            this.errorDetail = detail != null ? detail : "";
            this.apkFile = apkFile;
            this.sha256 = sha256 != null ? sha256 : "";
        }

        public static DownloadResult ok(File apkFile, String sha256) {
            return new DownloadResult(DownloadError.NONE, "", apkFile, sha256);
        }

        public static DownloadResult fail(DownloadError err, String detail) {
            return new DownloadResult(err, detail, null, "");
        }
    }

    public interface FreeSpaceProvider {
        long getAvailableBytes(File dir);
    }

    private final FreeSpaceProvider freeSpaceProvider;

    public UpdateDownloader() {
        this(new FreeSpaceProvider() {
            @Override
            public long getAvailableBytes(File dir) {
                try {
                    StatFs stat = new StatFs(dir.getAbsolutePath());
                    return stat.getAvailableBytes();
                } catch (Exception e) {
                    return Long.MAX_VALUE;
                }
            }
        });
    }

    public UpdateDownloader(FreeSpaceProvider freeSpaceProvider) {
        this.freeSpaceProvider = freeSpaceProvider;
    }

    public DownloadResult download(
            UpdateManifest manifest,
            UpdateManifest.UpdateAsset asset,
            File stagingDir,
            AtomicBoolean cancelFlag,
            ProgressListener listener) {
        if (!stagingDir.exists() && !stagingDir.mkdirs()) {
            return DownloadResult.fail(DownloadError.DOWNLOAD_FAILED, "Unable to create staging directory");
        }

        long requiredBytes = asset.sizeBytes + (16L * 1024L * 1024L);
        long avail = freeSpaceProvider.getAvailableBytes(stagingDir);
        if (avail >= 0 && avail < requiredBytes) {
            return DownloadResult.fail(DownloadError.INSUFFICIENT_STORAGE, "Insufficient free storage for update");
        }

        File partFile = new File(stagingDir, "balal-" + manifest.channel + "-" + asset.versionCode + ".apk.part");
        File finalFile = new File(stagingDir, "balal-" + manifest.channel + "-" + asset.versionCode + ".apk");
        if (partFile.exists()) {
            partFile.delete();
        }
        if (finalFile.exists()) {
            finalFile.delete();
        }

        HttpURLConnection conn = null;
        try {
            String currentUrl = asset.url;
            int code = -1;
            for (int hop = 0; hop < 5; hop++) {
                URL url = new URL(currentUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("User-Agent", "BalalGram-Android-Updater");

                code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307
                        || code == 308) {
                    String location = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (location == null || location.isEmpty()) {
                        return DownloadResult.fail(DownloadError.DOWNLOAD_FAILED, "Redirect without Location");
                    }
                    URL next = new URL(url, location);
                    if (!"https".equalsIgnoreCase(next.getProtocol()) && !"127.0.0.1".equals(url.getHost())) {
                        return DownloadResult.fail(DownloadError.DOWNLOAD_FAILED, "Blocked non-HTTPS redirect");
                    }
                    currentUrl = next.toString();
                    continue;
                }
                break;
            }
            if (conn == null || code < 200 || code >= 300) {
                return DownloadResult.fail(DownloadError.DOWNLOAD_FAILED, "HTTP " + code);
            }

            long totalRead = 0L;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[16384];
            try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(partFile)) {
                int read;
                while ((read = in.read(buf)) != -1) {
                    if (cancelFlag != null && cancelFlag.get()) {
                        out.flush();
                        partFile.delete();
                        return DownloadResult.fail(DownloadError.CANCELLED, "Download cancelled");
                    }
                    out.write(buf, 0, read);
                    md.update(buf, 0, read);
                    totalRead += read;
                    if (totalRead > asset.sizeBytes + 4096L) {
                        partFile.delete();
                        return DownloadResult.fail(DownloadError.SIZE_MISMATCH, "Downloaded stream exceeds expected file size");
                    }
                    if (listener != null) {
                        listener.onProgress(totalRead, asset.sizeBytes);
                    }
                }
                out.getFD().sync();
            }

            if (totalRead != asset.sizeBytes) {
                partFile.delete();
                return DownloadResult.fail(DownloadError.SIZE_MISMATCH, "Expected " + asset.sizeBytes + " bytes, got " + totalRead);
            }

            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            String actualSha = hex.toString();
            if (!asset.sha256.equalsIgnoreCase(actualSha)) {
                partFile.delete();
                return DownloadResult.fail(DownloadError.CHECKSUM_MISMATCH, "APK SHA-256 checksum mismatch");
            }

            if (!partFile.renameTo(finalFile)) {
                partFile.delete();
                return DownloadResult.fail(DownloadError.DOWNLOAD_FAILED, "Failed to finalize downloaded APK");
            }
            return DownloadResult.ok(finalFile, actualSha);
        } catch (UnknownHostException | SocketTimeoutException e) {
            partFile.delete();
            return DownloadResult.fail(DownloadError.NO_INTERNET, e.getMessage());
        } catch (IOException e) {
            partFile.delete();
            return DownloadResult.fail(DownloadError.DOWNLOAD_FAILED, e.getMessage());
        } catch (Exception e) {
            partFile.delete();
            return DownloadResult.fail(DownloadError.DOWNLOAD_FAILED, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
