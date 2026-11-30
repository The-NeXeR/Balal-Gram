package org.telegram.messenger.balalgram.updates;

import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Strict JSON parser and validator for BalalGram update manifests.
 */
public final class UpdateManifestParser {

    public static final class ParseException extends Exception {
        public ParseException(String message) {
            super(message);
        }

        public ParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static final Pattern SHA256_RE = Pattern.compile("[0-9a-fA-F]{64}");
    private static final Set<String> ALLOWED_HOSTS = new HashSet<>(Arrays.asList(
            "github.com",
            "objects.githubusercontent.com",
            "github-releases.githubusercontent.com",
            "release-assets.githubusercontent.com",
            "api.github.com"
    ));

    private UpdateManifestParser() {
    }

    public static UpdateManifest parse(String rawJson) throws ParseException {
        return parse(rawJson, false);
    }

    public static UpdateManifest parse(String rawJson, boolean allowLoopbackHttpForTests) throws ParseException {
        if (TextUtils.isEmpty(rawJson)) {
            throw new ParseException("Empty update manifest");
        }
        try {
            JSONObject obj = new JSONObject(rawJson);
            int schema = obj.optInt("schema_version", -1);
            if (schema != UpdateManifest.SUPPORTED_SCHEMA_VERSION) {
                throw new ParseException("Unsupported schema_version: " + schema);
            }
            String appId = requireNonEmptyString(obj, "application_id");
            String product = requireNonEmptyString(obj, "product_name");
            String channel = requireNonEmptyString(obj, "channel");
            if (!"stable".equals(channel) && !"beta".equals(channel)) {
                throw new ParseException("Invalid release channel: " + channel);
            }
            String tag = obj.optString("tag", "");
            String versionName = requireNonEmptyString(obj, "version_name");
            int versionCode = obj.optInt("version_code", -1);
            if (versionCode <= 0) {
                throw new ParseException("Invalid version_code: " + versionCode);
            }
            int minSupported = obj.optInt("min_supported_version_code", 1);
            if (minSupported < 1) {
                throw new ParseException("Invalid min_supported_version_code: " + minSupported);
            }
            String releaseDate = requireNonEmptyString(obj, "release_date");
            String releaseNotes = obj.optString("release_notes", "");
            int minSdk = obj.optInt("min_android_sdk", -1);
            if (minSdk < 21) {
                throw new ParseException("Invalid min_android_sdk: " + minSdk);
            }
            boolean mandatory = obj.optBoolean("mandatory", false);
            boolean withdrawn = obj.optBoolean("withdrawn", false);
            String supersededBy = obj.optString("superseded_by", "");
            String expiresAt = obj.optString("expires_at", "");
            String cert = requireNonEmptyString(obj, "signing_cert_sha256").replace(":", "").toLowerCase(Locale.US);
            if (!SHA256_RE.matcher(cert).matches()) {
                throw new ParseException("Invalid signing_cert_sha256 digest");
            }

            JSONArray arr = obj.optJSONArray("assets");
            if (arr == null || arr.length() == 0) {
                throw new ParseException("Manifest must contain at least one APK asset");
            }
            List<UpdateManifest.UpdateAsset> assets = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null) {
                    throw new ParseException("Null asset entry at index " + i);
                }
                String name = item.optString("name", "");
                String abi = requireNonEmptyString(item, "abi");
                String url = requireNonEmptyString(item, "url");
                validateAssetUrl(url, allowLoopbackHttpForTests);
                long size = item.optLong("size_bytes", -1L);
                if (size <= 0L) {
                    throw new ParseException("Invalid asset size_bytes at index " + i);
                }
                String sha = requireNonEmptyString(item, "sha256").toLowerCase(Locale.US);
                if (!SHA256_RE.matcher(sha).matches()) {
                    throw new ParseException("Invalid asset sha256 at index " + i);
                }
                int assetMinSdk = item.optInt("min_android_sdk", minSdk);
                int assetVersionCode = item.optInt("version_code", versionCode);
                if (assetMinSdk < 21 || assetVersionCode <= 0) {
                    throw new ParseException("Invalid asset SDK/versionCode at index " + i);
                }
                assets.add(new UpdateManifest.UpdateAsset(name, abi, url, size, sha, assetMinSdk, assetVersionCode));
            }

            String keyId = obj.optString("key_id", "");
            String signature = obj.optString("signature", "");

            return new UpdateManifest(
                    schema, appId, product, channel, tag, versionName, versionCode, minSupported,
                    releaseDate, releaseNotes, minSdk, mandatory, withdrawn, supersededBy, expiresAt,
                    cert, assets, keyId, signature
            );
        } catch (ParseException pe) {
            throw pe;
        } catch (Exception e) {
            throw new ParseException("Malformed manifest JSON: " + e.getMessage(), e);
        }
    }

    private static String requireNonEmptyString(JSONObject obj, String key) throws ParseException {
        if (!obj.has(key) || obj.isNull(key)) {
            throw new ParseException("Missing required field: " + key);
        }
        String val = obj.optString(key, "").trim();
        if (val.isEmpty()) {
            throw new ParseException("Empty required field: " + key);
        }
        return val;
    }

    private static void validateAssetUrl(String url, boolean allowLoopbackHttpForTests) throws ParseException {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.US) : "";
            String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.US) : "";
            if (allowLoopbackHttpForTests && "http".equals(scheme) && ("127.0.0.1".equals(host) || "localhost".equals(host))) {
                return;
            }
            if (!"https".equals(scheme)) {
                throw new ParseException("Asset URL must use HTTPS: " + url);
            }
            if (!ALLOWED_HOSTS.contains(host) && !host.endsWith(".githubusercontent.com")) {
                throw new ParseException("Untrusted asset host: " + host);
            }
        } catch (ParseException pe) {
            throw pe;
        } catch (Exception e) {
            throw new ParseException("Invalid asset URL: " + url, e);
        }
    }
}
