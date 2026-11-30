import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import org.telegram.messenger.balalgram.updates.Ed25519Verifier;
import org.telegram.messenger.balalgram.updates.GitHubReleaseProvider;
import org.telegram.messenger.balalgram.updates.UpdateChecker;
import org.telegram.messenger.balalgram.updates.UpdateDownloader;
import org.telegram.messenger.balalgram.updates.UpdateInstaller;
import org.telegram.messenger.balalgram.updates.UpdateManifest;
import org.telegram.messenger.balalgram.updates.UpdateManifestParser;
import org.telegram.messenger.balalgram.updates.UpdatePreferences;
import org.telegram.messenger.balalgram.updates.UpdateVerifier;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class BalalUpdaterTests {

    private static int assertions = 0;

    private static void check(boolean cond, String msg) {
        assertions++;
        if (!cond) {
            throw new AssertionError("FAILED: " + msg);
        }
    }

    private static void checkEq(Object actual, Object expected, String msg) {
        assertions++;
        if (actual == null ? expected != null : !actual.equals(expected)) {
            throw new AssertionError("FAILED (" + msg + "): expected=" + expected + " actual=" + actual);
        }
    }

    private static byte[] hex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static String hexStr(byte[] data) {
        return UpdateManifest.sha256Hex(data).replaceAll("^", "");
    }

    private static void testEd25519Vectors() {
        // RFC 8032 TEST 1
        byte[] pk1 = hex("d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a");
        byte[] sig1 = hex("e5564300c360ac729086e2cc806e828a84877f1eb8e5d974d873e06522490155"
                + "5fb8821590a33bacc61e39701cf9b46bd25bf5f0595bbe24655141438e7a100b");
        check(Ed25519Verifier.verify(pk1, new byte[0], sig1), "RFC 8032 vector 1 valid");

        // RFC 8032 TEST 2
        byte[] pk2 = hex("3d4017c3e843895a92b70aa74d1b7ebc9c982ccf2ec4968cc0cd55f12af4660c");
        byte[] sig2 = hex("92a009a9f0d4cab8720e820b5f642540a2b27b5416503f8fb3762223ebdb69da"
                + "085ac1e43e15996e458f3613d0f11d8c387b2eaeb4302aeeb00d291612bb0c00");
        check(Ed25519Verifier.verify(pk2, new byte[]{'r'}, sig2), "RFC 8032 vector 2 valid");

        // RFC 8032 TEST 3
        byte[] pk3 = hex("fc51cd8e6218a1a38da47ed00230f0580816ed13ba3303ac5deb911548908025");
        byte[] sig3 = hex("6291d657deec24024827e69c3abe01a30ce548a284743a445e3680d7db5ac3ac"
                + "18ff9b538d16f290ae67f760984dc6594a7c15e9716ed28dc027beceea1ec40a");
        check(Ed25519Verifier.verify(pk3, new byte[]{(byte) 0xaf, (byte) 0x82}, sig3), "RFC 8032 vector 3 valid");

        // Tamper rejection
        byte[] badSig = Arrays.copyOf(sig2, sig2.length);
        badSig[10] ^= 0x01;
        check(!Ed25519Verifier.verify(pk2, new byte[]{'r'}, badSig), "Tampered Ed25519 signature rejected");
        check(!Ed25519Verifier.verify(pk2, new byte[]{'x'}, sig2), "Wrong message rejected");
        check(!Ed25519Verifier.verify(new byte[31], new byte[]{'r'}, sig2), "Short public key rejected");
    }

    private static void testCrossSignedPythonManifestAndChecker(String signedManifestPath, String keyringJson) throws Exception {
        if (signedManifestPath == null || signedManifestPath.isEmpty()) {
            return;
        }
        String json = new String(Files.readAllBytes(new File(signedManifestPath).toPath()), StandardCharsets.UTF_8);
        UpdateManifest parsed = UpdateManifestParser.parse(json, false);
        boolean sigOk = Ed25519Verifier.verifyFromKeyring(keyringJson, parsed.keyId, parsed.toCanonicalPayloadBytes(), parsed.signature);
        check(sigOk, "Java Ed25519Verifier verifies Python-signed manifest with emojis & URLs");

        UpdateChecker.CheckConfig okCfg = new UpdateChecker.CheckConfig(
                "com.balalgram.messenger", 73038, 34, new String[]{"arm64-v8a"},
                "stable", parsed.signingCertSha256, parsed.signingCertSha256, keyringJson,
                true, false, UpdateChecker.parseIso8601UtcMs("2026-12-01T12:00:00Z")
        );
        UpdateChecker.CheckResult res = UpdateChecker.evaluateManifestJson(json, okCfg);
        checkEq(res.status, UpdateChecker.Status.UPDATE_AVAILABLE, "Valid signed manifest reports UPDATE_AVAILABLE");

        // Tamper release notes -> Ed25519 verification MUST fail (never fall back silently)
        String tampered = json.replace("Released", "Hacked");
        UpdateChecker.CheckResult badRes = UpdateChecker.evaluateManifestJson(tampered, okCfg);
        checkEq(badRes.status, UpdateChecker.Status.SIGNATURE_INVALID, "Tampered signed manifest rejected with SIGNATURE_INVALID");
    }

    private static void testManifestAndCheckerCases() {
        final String cert = repeat('a', 64);
        final String sha = repeat('b', 64);
        String valid = "{"
                + "\"schema_version\":1,"
                + "\"application_id\":\"com.balalgram.messenger\","
                + "\"product_name\":\"BalalGram\","
                + "\"channel\":\"stable\","
                + "\"tag\":\"v13.3.0-stable\","
                + "\"version_name\":\"13.3.0\","
                + "\"version_code\":73048,"
                + "\"min_supported_version_code\":73000,"
                + "\"release_date\":\"2026-12-01T00:00:00Z\","
                + "\"release_notes\":\"Bug fixes\","
                + "\"min_android_sdk\":23,"
                + "\"mandatory\":false,"
                + "\"withdrawn\":false,"
                + "\"superseded_by\":\"\","
                + "\"expires_at\":\"2027-01-01T00:00:00Z\","
                + "\"signing_cert_sha256\":\"" + cert + "\","
                + "\"assets\":[{\"name\":\"BalalGram.apk\",\"abi\":\"arm64-v8a\",\"url\":\"https://github.com/The-NeXeR/Balal-Gram/releases/download/v1/a.apk\",\"size_bytes\":1024,\"sha256\":\"" + sha + "\",\"min_android_sdk\":23,\"version_code\":73048}]"
                + "}";

        long now = UpdateChecker.parseIso8601UtcMs("2026-12-15T00:00:00Z");
        UpdateChecker.CheckConfig baseCfg = new UpdateChecker.CheckConfig(
                "com.balalgram.messenger", 73038, 34, new String[]{"arm64-v8a"},
                "stable", cert, cert, "{}", false, false, now
        );

        checkEq(UpdateChecker.evaluateManifestJson(valid, baseCfg).status, UpdateChecker.Status.UPDATE_AVAILABLE, "Valid manifest UPDATE_AVAILABLE");
        checkEq(UpdateChecker.evaluateManifestJson("{bad", baseCfg).status, UpdateChecker.Status.INVALID_METADATA, "Invalid JSON rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("\"application_id\":\"com.balalgram.messenger\",", ""), baseCfg).status,
                UpdateChecker.Status.INVALID_METADATA, "Missing application_id rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("\"com.balalgram.messenger\"", "\"org.other.app\""), baseCfg).status,
                UpdateChecker.Status.PACKAGE_MISMATCH, "Wrong application_id rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("\"channel\":\"stable\"", "\"channel\":\"beta\""), baseCfg).status,
                UpdateChecker.Status.CHANNEL_MISMATCH, "Wrong channel rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("73048", "73038"), baseCfg).status,
                UpdateChecker.Status.UP_TO_DATE, "Same versionCode reports UP_TO_DATE");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("73048", "73000"), baseCfg).status,
                UpdateChecker.Status.UP_TO_DATE, "Older versionCode blocked from downgrade");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("\"min_android_sdk\":23", "\"min_android_sdk\":35"), baseCfg).status,
                UpdateChecker.Status.UNSUPPORTED_SDK, "Unsupported SDK rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("https://github.com", "http://github.com"), baseCfg).status,
                UpdateChecker.Status.INVALID_METADATA, "Insecure HTTP URL rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("https://github.com", "https://evil.example.com"), baseCfg).status,
                UpdateChecker.Status.INVALID_METADATA, "Untrusted host rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("\"sha256\":\"" + sha + "\"", "\"sha256\":\"xyz\""), baseCfg).status,
                UpdateChecker.Status.INVALID_METADATA, "Invalid checksum rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("\"withdrawn\":false", "\"withdrawn\":true"), baseCfg).status,
                UpdateChecker.Status.RELEASE_WITHDRAWN, "Withdrawn release rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("2027-01-01T00:00:00Z", "2026-12-01T00:00:00Z"), baseCfg).status,
                UpdateChecker.Status.RELEASE_EXPIRED, "Expired release rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace("\"arm64-v8a\"", "\"x86_64\""), baseCfg).status,
                UpdateChecker.Status.UNSUPPORTED_ABI, "Unsupported ABI rejected");
        checkEq(UpdateChecker.evaluateManifestJson(valid.replace(cert, repeat('c', 64)), baseCfg).status,
                UpdateChecker.Status.SIGNATURE_MISMATCH, "Cert mismatch rejected");

        // Missing signature when requireManifestSignature=true MUST reject without fallback
        UpdateChecker.CheckConfig reqSigCfg = new UpdateChecker.CheckConfig(
                "com.balalgram.messenger", 73038, 34, new String[]{"arm64-v8a"},
                "stable", cert, cert, "{}", true, false, now
        );
        checkEq(UpdateChecker.evaluateManifestJson(valid, reqSigCfg).status, UpdateChecker.Status.SIGNATURE_INVALID, "Unsigned rejected when signature required");
    }

    private static void testProviderNetworkStates(File tmpDir) {
        Context ctx = new Context("com.balalgram.messenger", tmpDir);
        UpdatePreferences prefs = new UpdatePreferences(ctx);
        UpdateChecker.CheckConfig cfg = new UpdateChecker.CheckConfig(
                "com.balalgram.messenger", 73038, 34, new String[]{"arm64-v8a"},
                "stable", repeat('a', 64), "", "{}", false, false, System.currentTimeMillis()
        );

        // 1. Timeout -> NO_INTERNET (never UP_TO_DATE)
        GitHubReleaseProvider timeoutProv = new GitHubReleaseProvider("https://api.github.com", "o", "r",
                (u, etag, t) -> { throw new SocketTimeoutException("timed out"); });
        UpdateChecker.CheckResult rTimeout = UpdateChecker.evaluateFetch(timeoutProv.fetchLatestManifest("stable", prefs, true), cfg);
        checkEq(rTimeout.status, UpdateChecker.Status.NO_INTERNET, "Network timeout maps to NO_INTERNET");
        check(!rTimeout.networkReachable, "Timeout marks networkReachable=false");

        // 2. Rate limit 429 + subsequent cooldown
        GitHubReleaseProvider rateProv = new GitHubReleaseProvider("https://api.github.com", "o", "r",
                (u, etag, t) -> new GitHubReleaseProvider.HttpResponse(429, "", "", (System.currentTimeMillis() / 1000L) + 120));
        checkEq(UpdateChecker.evaluateFetch(rateProv.fetchLatestManifest("stable", prefs, true), cfg).status,
                UpdateChecker.Status.RATE_LIMITED, "429 maps to RATE_LIMITED");
        // Cooldown prevents unnecessary network hits when forceRefresh=false
        checkEq(UpdateChecker.evaluateFetch(timeoutProv.fetchLatestManifest("stable", prefs, false), cfg).status,
                UpdateChecker.Status.RATE_LIMITED, "Cooldown short-circuits to RATE_LIMITED");
        prefs.setRateLimitResetMs(0L);

        // 3. 502 server failure -> GITHUB_UNAVAILABLE
        GitHubReleaseProvider errProv = new GitHubReleaseProvider("https://api.github.com", "o", "r",
                (u, etag, t) -> new GitHubReleaseProvider.HttpResponse(502, "", "", 0L));
        checkEq(UpdateChecker.evaluateFetch(errProv.fetchLatestManifest("stable", prefs, true), cfg).status,
                UpdateChecker.Status.GITHUB_UNAVAILABLE, "502 maps to GITHUB_UNAVAILABLE");

        // 4. 304 Not Modified ETag
        GitHubReleaseProvider cachedProv = new GitHubReleaseProvider("https://api.github.com", "o", "r",
                (u, etag, t) -> new GitHubReleaseProvider.HttpResponse(304, "", "\"v1\"", 0L));
        checkEq(UpdateChecker.evaluateFetch(cachedProv.fetchLatestManifest("stable", prefs, false), cfg).status,
                UpdateChecker.Status.UP_TO_DATE, "304 ETag maps cleanly");
    }

    private static void testDownloaderVerifierAndInstaller(File tmpDir) throws Exception {
        // Create valid dummy APK zip containing AndroidManifest.xml
        File srcApk = new File(tmpDir, "src.apk");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(srcApk))) {
            zos.putNextEntry(new ZipEntry("AndroidManifest.xml"));
            zos.write("BALAL_TEST_MANIFEST".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        final byte[] apkBytes = Files.readAllBytes(srcApk.toPath());
        final String apkSha = UpdateManifest.sha256Hex(apkBytes);
        final String cert = repeat('d', 64);

        final AtomicInteger failFirst = new AtomicInteger(1);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = server.getAddress().getPort();
        server.createContext("/good.apk", new HttpHandler() {
            @Override public void handle(HttpExchange ex) throws IOException {
                if (failFirst.getAndDecrement() > 0) {
                    ex.sendResponseHeaders(503, -1);
                    ex.close();
                    return;
                }
                ex.sendResponseHeaders(200, apkBytes.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(apkBytes);
                }
            }
        });
        server.createContext("/badsize.apk", new HttpHandler() {
            @Override public void handle(HttpExchange ex) throws IOException {
                byte[] truncated = Arrays.copyOf(apkBytes, apkBytes.length - 5);
                ex.sendResponseHeaders(200, truncated.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(truncated);
                }
            }
        });
        server.createContext("/badsha.apk", new HttpHandler() {
            @Override public void handle(HttpExchange ex) throws IOException {
                byte[] flipped = Arrays.copyOf(apkBytes, apkBytes.length);
                flipped[0] ^= 0x01;
                ex.sendResponseHeaders(200, flipped.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(flipped);
                }
            }
        });
        server.start();
        try {
            File stageDir = new File(tmpDir, "stage");
            String baseUrl = "http://127.0.0.1:" + port;
            UpdateManifest.UpdateAsset asset = new UpdateManifest.UpdateAsset("a.apk", "arm64-v8a", baseUrl + "/good.apk", apkBytes.length, apkSha, 23, 73048);
            UpdateManifest manifest = new UpdateManifest(1, "com.balalgram.messenger", "BalalGram", "stable", "v1", "13.3.0", 73048, 73000,
                    "2026-12-01T00:00:00Z", "notes", 23, false, false, "", "", cert, Collections.singletonList(asset), "", "");

            // Insufficient storage blocked
            UpdateDownloader lowSpaceDl = new UpdateDownloader(dir -> 1024L);
            checkEq(lowSpaceDl.download(manifest, asset, stageDir, null, null).error,
                    UpdateDownloader.DownloadError.INSUFFICIENT_STORAGE, "Insufficient storage blocked");

            // Interrupted / 503 then retry succeeds
            UpdateDownloader dl = new UpdateDownloader(dir -> 100L * 1024L * 1024L);
            checkEq(dl.download(manifest, asset, stageDir, null, null).error,
                    UpdateDownloader.DownloadError.DOWNLOAD_FAILED, "Initial 503 fails download");
            final AtomicBoolean gotProgress = new AtomicBoolean(false);
            UpdateDownloader.DownloadResult okDl = dl.download(manifest, asset, stageDir, new AtomicBoolean(false), (d, t) -> gotProgress.set(true));
            checkEq(okDl.error, UpdateDownloader.DownloadError.NONE, "Retry download succeeds cleanly");
            check(gotProgress.get(), "Progress callback invoked");

            // Cancellation cleans partial
            UpdateDownloader.DownloadResult cancelDl = dl.download(manifest, asset, stageDir, new AtomicBoolean(true), null);
            checkEq(cancelDl.error, UpdateDownloader.DownloadError.CANCELLED, "Cancel stops download cleanly");

            // Re-download good file after cancel cleared it
            okDl = dl.download(manifest, asset, stageDir, null, null);
            checkEq(okDl.error, UpdateDownloader.DownloadError.NONE, "Fresh download ready for verify");

            // UpdateVerifier checks on okDl.apkFile (before negative downloader tests clear same staging filename)
            UpdateVerifier.ApkInspector validInspector = f -> new UpdateVerifier.ApkMetadata("com.balalgram.messenger", 73048, 23, Collections.singletonList(cert));
            UpdateVerifier.VerificationResult vOk = UpdateVerifier.verifyDownloadedApk(
                    okDl.apkFile, manifest, asset, "com.balalgram.messenger", 73038, 34, cert, cert, "{}", false, validInspector);
            check(vOk.valid, "UpdateVerifier accepts valid signed matching APK: " + vOk.error + " / " + vOk.detail);

            // Wrong file size
            UpdateManifest.UpdateAsset badSizeAsset = new UpdateManifest.UpdateAsset("a.apk", "arm64-v8a", baseUrl + "/badsize.apk", apkBytes.length, apkSha, 23, 73048);
            checkEq(dl.download(manifest, badSizeAsset, stageDir, null, null).error,
                    UpdateDownloader.DownloadError.SIZE_MISMATCH, "Truncated download fails SIZE_MISMATCH");

            // Wrong checksum
            UpdateManifest.UpdateAsset badShaAsset = new UpdateManifest.UpdateAsset("a.apk", "arm64-v8a", baseUrl + "/badsha.apk", apkBytes.length, apkSha, 23, 73048);
            checkEq(dl.download(manifest, badShaAsset, stageDir, null, null).error,
                    UpdateDownloader.DownloadError.CHECKSUM_MISMATCH, "Tampered APK fails CHECKSUM_MISMATCH");

            // Re-download clean okDl for installer handoff test
            okDl = dl.download(manifest, asset, stageDir, null, null);
            checkEq(okDl.error, UpdateDownloader.DownloadError.NONE, "Clean APK ready for installer test");

            // UpdateVerifier rejects cert mismatch and deletes APK
            File tempBad = new File(tmpDir, "temp_bad.apk");
            Files.write(tempBad.toPath(), apkBytes);
            UpdateVerifier.VerificationResult vBadCert = UpdateVerifier.verifyDownloadedApk(
                    tempBad, manifest, asset, "com.balalgram.messenger", 73038, 34, repeat('e', 64), "", "{}", false, validInspector);
            checkEq(vBadCert.error, UpdateVerifier.VerifyError.CERT_MISMATCH, "UpdateVerifier blocks cert mismatch");
            check(!tempBad.exists(), "UpdateVerifier deletes rejected APK");

            // UpdateVerifier rejects downgrade
            File tempDown = new File(tmpDir, "temp_down.apk");
            Files.write(tempDown.toPath(), apkBytes);
            UpdateVerifier.VerificationResult vDown = UpdateVerifier.verifyDownloadedApk(
                    tempDown, manifest, asset, "com.balalgram.messenger", 73048, 34, cert, cert, "{}", false, validInspector);
            checkEq(vDown.error, UpdateVerifier.VerifyError.DOWNGRADE_BLOCKED, "UpdateVerifier blocks downgrade");

            // UpdateVerifier rejects package mismatch
            File tempPkg = new File(tmpDir, "temp_pkg.apk");
            Files.write(tempPkg.toPath(), apkBytes);
            UpdateVerifier.VerificationResult vPkg = UpdateVerifier.verifyDownloadedApk(
                    tempPkg, manifest, asset, "com.balalgram.messenger", 73038, 34, cert, cert, "{}", false,
                    f -> new UpdateVerifier.ApkMetadata("com.evil.pkg", 73048, 23, Collections.singletonList(cert)));
            checkEq(vPkg.error, UpdateVerifier.VerifyError.PACKAGE_MISMATCH, "UpdateVerifier blocks package mismatch");

            // UpdateInstaller permission denied vs valid handoff vs launch exception (cancel/error)
            Context ctx = new Context("com.balalgram.messenger", tmpDir);
            UpdateInstaller.HandoffOutcome permOut = UpdateInstaller.installVerifiedApk(ctx, okDl.apkFile, new UpdateInstaller.PlatformInstaller() {
                @Override public boolean canRequestPackageInstalls(Context c) { return false; }
                @Override public Uri getContentUri(Context c, File f) { return Uri.parse("content://x/a.apk"); }
                @Override public void launchIntent(Context c, Intent i) {}
            });
            checkEq(permOut, UpdateInstaller.HandoffOutcome.NEEDS_UNKNOWN_SOURCES_PERMISSION, "Missing install permission handled cleanly");

            final Intent[] captured = new Intent[1];
            UpdateInstaller.HandoffOutcome okOut = UpdateInstaller.installVerifiedApk(ctx, okDl.apkFile, new UpdateInstaller.PlatformInstaller() {
                @Override public boolean canRequestPackageInstalls(Context c) { return true; }
                @Override public Uri getContentUri(Context c, File f) { return Uri.parse("content://com.balalgram.messenger.provider/cache/balal_updates/" + f.getName()); }
                @Override public void launchIntent(Context c, Intent i) { captured[0] = i; }
            });
            checkEq(okOut, UpdateInstaller.HandoffOutcome.LAUNCHED_INSTALLER, "Valid APK handoff succeeds");
            check(captured[0] != null && (captured[0].flags & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0, "Install intent grants URI read permission");
            checkEq(UpdateInstaller.installVerifiedApk(ctx, new File(tmpDir, "missing.apk"), UpdateInstaller.androidPlatform()),
                    UpdateInstaller.HandoffOutcome.INVALID_FILE, "Missing APK returns INVALID_FILE");
        } finally {
            server.stop(0);
        }
    }

    private static String repeat(char c, int count) {
        char[] arr = new char[count];
        Arrays.fill(arr, c);
        return new String(arr);
    }

    public static void main(String[] args) throws Exception {
        String signedManifestPath = args.length > 0 ? args[0] : "";
        String keyringJson = args.length > 1 ? args[1] : "";
        File tmpDir = Files.createTempDirectory("balal_updater_tests_").toFile();
        try {
            testEd25519Vectors();
            testCrossSignedPythonManifestAndChecker(signedManifestPath, keyringJson);
            testManifestAndCheckerCases();
            testProviderNetworkStates(tmpDir);
            testDownloaderVerifierAndInstaller(tmpDir);
            System.out.println("ALL JAVA 8 UPDATER TESTS PASSED: " + assertions + " assertions verified, 0 failures.");
        } finally {
            deleteRec(tmpDir);
        }
    }

    private static void deleteRec(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRec(c);
            }
        }
        f.delete();
    }
}
