package org.telegram.messenger.balalgram.updates;

import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

/**
 * Discovers published BalalGram releases and fetches update-manifest-<channel>.json from GitHub Releases.
 */
public final class GitHubReleaseProvider {

    public interface HttpTransport {
        HttpResponse get(String url, String ifNoneMatch, int timeoutMs) throws IOException;
    }

    public static final class HttpResponse {
        public final int statusCode;
        public final String body;
        public final String etag;
        public final long rateLimitResetSeconds;

        public HttpResponse(int statusCode, String body, String etag, long rateLimitResetSeconds) {
            this.statusCode = statusCode;
            this.body = body != null ? body : "";
            this.etag = etag != null ? etag : "";
            this.rateLimitResetSeconds = rateLimitResetSeconds;
        }
    }

    public enum FetchError {
        NONE,
        NO_INTERNET,
        GITHUB_UNAVAILABLE,
        RATE_LIMITED,
        NO_RELEASE_PUBLISHED,
        INVALID_METADATA
    }

    public static final class FetchResult {
        public final FetchError error;
        public final String errorDetail;
        public final String manifestJson;
        public final boolean notModified;

        private FetchResult(FetchError error, String errorDetail, String manifestJson, boolean notModified) {
            this.error = error;
            this.errorDetail = errorDetail != null ? errorDetail : "";
            this.manifestJson = manifestJson;
            this.notModified = notModified;
        }

        public static FetchResult ok(String manifestJson) {
            return new FetchResult(FetchError.NONE, "", manifestJson, false);
        }

        public static FetchResult cached() {
            return new FetchResult(FetchError.NONE, "", null, true);
        }

        public static FetchResult fail(FetchError error, String detail) {
            return new FetchResult(error, detail, null, false);
        }
    }

    public static final class DefaultHttpTransport implements HttpTransport {
        @Override
        public HttpResponse get(String urlStr, String ifNoneMatch, int timeoutMs) throws IOException {
            String currentUrl = urlStr;
            for (int hop = 0; hop < 5; hop++) {
                HttpURLConnection conn = null;
                try {
                    URL url = new URL(currentUrl);
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(timeoutMs);
                    conn.setReadTimeout(timeoutMs);
                    conn.setInstanceFollowRedirects(false);
                    conn.setRequestProperty("Accept", "application/vnd.github+json");
                    conn.setRequestProperty("User-Agent", "BalalGram-Android-Updater");
                    if (!TextUtils.isEmpty(ifNoneMatch) && hop == 0) {
                        conn.setRequestProperty("If-None-Match", ifNoneMatch);
                    }
                    int code = conn.getResponseCode();
                    if (code == HttpURLConnection.HTTP_MOVED_TEMP
                            || code == HttpURLConnection.HTTP_MOVED_PERM
                            || code == HttpURLConnection.HTTP_SEE_OTHER
                            || code == 307
                            || code == 308) {
                        String location = conn.getHeaderField("Location");
                        if (TextUtils.isEmpty(location)) {
                            throw new IOException("Redirect without Location header");
                        }
                        URL next = new URL(url, location);
                        if (!"https".equalsIgnoreCase(next.getProtocol()) && !url.getHost().equals("127.0.0.1")) {
                            throw new IOException("Blocked insecure redirect protocol: " + next.getProtocol());
                        }
                        currentUrl = next.toString();
                        continue;
                    }
                    String etag = conn.getHeaderField("ETag");
                    long reset = 0L;
                    String resetHeader = conn.getHeaderField("X-RateLimit-Reset");
                    if (!TextUtils.isEmpty(resetHeader)) {
                        try {
                            reset = Long.parseLong(resetHeader.trim());
                        } catch (NumberFormatException ignore) {
                        }
                    }
                    InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                    String body = "";
                    if (stream != null) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buf = new byte[8192];
                        int read;
                        while ((read = stream.read(buf)) != -1) {
                            baos.write(buf, 0, read);
                            if (baos.size() > 2 * 1024 * 1024) {
                                throw new IOException("Response exceeds 2 MB cap");
                            }
                        }
                        body = new String(baos.toByteArray(), StandardCharsets.UTF_8);
                    }
                    return new HttpResponse(code, body, etag, reset);
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
            throw new IOException("Too many redirects");
        }
    }

    private final String apiBaseUrl;
    private final String owner;
    private final String repo;
    private final HttpTransport transport;

    public GitHubReleaseProvider(String owner, String repo) {
        this("https://api.github.com", owner, repo, new DefaultHttpTransport());
    }

    public GitHubReleaseProvider(String apiBaseUrl, String owner, String repo, HttpTransport transport) {
        this.apiBaseUrl = apiBaseUrl.endsWith("/") ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1) : apiBaseUrl;
        this.owner = owner;
        this.repo = repo;
        this.transport = transport;
    }

    public FetchResult fetchLatestManifest(String channel, UpdatePreferences prefs, boolean forceRefresh) {
        long nowMs = System.currentTimeMillis();
        if (!forceRefresh && prefs != null && prefs.getRateLimitResetMs() > nowMs) {
            return FetchResult.fail(FetchError.RATE_LIMITED, "GitHub API cooldown active");
        }
        String releasesUrl = apiBaseUrl + "/repos/" + owner + "/" + repo + "/releases?per_page=15";
        String etag = (!forceRefresh && prefs != null) ? prefs.getEtag() : "";
        HttpResponse resp;
        try {
            resp = transport.get(releasesUrl, etag, 15000);
        } catch (UnknownHostException | SocketTimeoutException e) {
            return FetchResult.fail(FetchError.NO_INTERNET, e.getMessage());
        } catch (IOException e) {
            return FetchResult.fail(FetchError.GITHUB_UNAVAILABLE, e.getMessage());
        }

        if (resp.statusCode == 304) {
            return FetchResult.cached();
        }
        if (resp.statusCode == 403 || resp.statusCode == 429) {
            if (prefs != null) {
                long resetMs = resp.rateLimitResetSeconds > 0 ? resp.rateLimitResetSeconds * 1000L : nowMs + 15 * 60 * 1000L;
                prefs.setRateLimitResetMs(resetMs);
            }
            return FetchResult.fail(FetchError.RATE_LIMITED, "HTTP " + resp.statusCode);
        }
        if (resp.statusCode == 404) {
            return FetchResult.fail(FetchError.NO_RELEASE_PUBLISHED, "No GitHub releases found");
        }
        if (resp.statusCode < 200 || resp.statusCode >= 300) {
            return FetchResult.fail(FetchError.GITHUB_UNAVAILABLE, "HTTP " + resp.statusCode);
        }
        if (prefs != null && !TextUtils.isEmpty(resp.etag)) {
            prefs.setEtag(resp.etag);
        }

        String manifestName = "update-manifest-" + channel + ".json";
        String manifestUrl = findManifestAssetUrl(resp.body, channel, manifestName);
        if (TextUtils.isEmpty(manifestUrl)) {
            return FetchResult.fail(FetchError.NO_RELEASE_PUBLISHED, "No matching release with " + manifestName);
        }

        HttpResponse mResp;
        try {
            mResp = transport.get(manifestUrl, "", 15000);
        } catch (UnknownHostException | SocketTimeoutException e) {
            return FetchResult.fail(FetchError.NO_INTERNET, e.getMessage());
        } catch (IOException e) {
            return FetchResult.fail(FetchError.GITHUB_UNAVAILABLE, e.getMessage());
        }
        if (mResp.statusCode < 200 || mResp.statusCode >= 300 || TextUtils.isEmpty(mResp.body)) {
            return FetchResult.fail(FetchError.INVALID_METADATA, "Failed to download manifest HTTP " + mResp.statusCode);
        }
        return FetchResult.ok(mResp.body);
    }

    private String findManifestAssetUrl(String jsonBody, String channel, String expectedAssetName) {
        try {
            JSONArray releases = new JSONArray(jsonBody);
            for (int i = 0; i < releases.length(); i++) {
                JSONObject rel = releases.optJSONObject(i);
                if (rel == null || rel.optBoolean("draft", false)) {
                    continue;
                }
                boolean prerelease = rel.optBoolean("prerelease", false);
                if (UpdatePreferences.CHANNEL_STABLE.equals(channel) && prerelease) {
                    continue;
                }
                if (UpdatePreferences.CHANNEL_BETA.equals(channel) && !prerelease) {
                    // Beta track checks prereleases with update-manifest-beta.json
                    continue;
                }
                JSONArray assets = rel.optJSONArray("assets");
                if (assets == null) {
                    continue;
                }
                for (int j = 0; j < assets.length(); j++) {
                    JSONObject asset = assets.optJSONObject(j);
                    if (asset != null && expectedAssetName.equals(asset.optString("name", ""))) {
                        return asset.optString("browser_download_url", "");
                    }
                }
            }
        } catch (Exception ignore) {
        }
        return null;
    }
}
