package org.telegram.messenger.balalgram.updates;

import android.text.TextUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Immutable schema v1 representation of a BalalGram release update manifest.
 */
public final class UpdateManifest {

    public static final int SUPPORTED_SCHEMA_VERSION = 1;

    public static final class UpdateAsset {
        public final String name;
        public final String abi;
        public final String url;
        public final long sizeBytes;
        public final String sha256;
        public final int minAndroidSdk;
        public final int versionCode;

        public UpdateAsset(String name, String abi, String url, long sizeBytes, String sha256, int minAndroidSdk, int versionCode) {
            this.name = name != null ? name : "";
            this.abi = abi != null ? abi : "";
            this.url = url != null ? url : "";
            this.sizeBytes = sizeBytes;
            this.sha256 = sha256 != null ? sha256.toLowerCase(Locale.US) : "";
            this.minAndroidSdk = minAndroidSdk;
            this.versionCode = versionCode;
        }
    }

    public final int schemaVersion;
    public final String applicationId;
    public final String productName;
    public final String channel;
    public final String tag;
    public final String versionName;
    public final int versionCode;
    public final int minSupportedVersionCode;
    public final String releaseDate;
    public final String releaseNotes;
    public final int minAndroidSdk;
    public final boolean mandatory;
    public final boolean withdrawn;
    public final String supersededBy;
    public final String expiresAt;
    public final String signingCertSha256;
    public final List<UpdateAsset> assets;
    public final String keyId;
    public final String signature;

    public UpdateManifest(
            int schemaVersion,
            String applicationId,
            String productName,
            String channel,
            String tag,
            String versionName,
            int versionCode,
            int minSupportedVersionCode,
            String releaseDate,
            String releaseNotes,
            int minAndroidSdk,
            boolean mandatory,
            boolean withdrawn,
            String supersededBy,
            String expiresAt,
            String signingCertSha256,
            List<UpdateAsset> assets,
            String keyId,
            String signature) {
        this.schemaVersion = schemaVersion;
        this.applicationId = applicationId;
        this.productName = productName;
        this.channel = channel;
        this.tag = tag != null ? tag : "";
        this.versionName = versionName;
        this.versionCode = versionCode;
        this.minSupportedVersionCode = minSupportedVersionCode;
        this.releaseDate = releaseDate;
        this.releaseNotes = releaseNotes != null ? releaseNotes : "";
        this.minAndroidSdk = minAndroidSdk;
        this.mandatory = mandatory;
        this.withdrawn = withdrawn;
        this.supersededBy = supersededBy != null ? supersededBy : "";
        this.expiresAt = expiresAt != null ? expiresAt : "";
        this.signingCertSha256 = signingCertSha256 != null ? signingCertSha256.toLowerCase(Locale.US) : "";
        this.assets = Collections.unmodifiableList(new ArrayList<>(assets));
        this.keyId = keyId != null ? keyId : "";
        this.signature = signature != null ? signature : "";
    }

    public UpdateAsset selectAssetForAbis(String[] supportedAbis) {
        if (supportedAbis != null) {
            for (String abi : supportedAbis) {
                for (UpdateAsset asset : assets) {
                    if (abi != null && abi.equals(asset.abi)) {
                        return asset;
                    }
                }
            }
        }
        for (UpdateAsset asset : assets) {
            if ("universal".equals(asset.abi)) {
                return asset;
            }
        }
        return null;
    }

    /**
     * Exact deterministic UTF-8 payload shared identically with scripts/generate_update_manifest.py.
     */
    public byte[] toCanonicalPayloadBytes() {
        String notesSha = sha256Hex(releaseNotes.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(512);
        sb.append("BALAL_UPDATE_MANIFEST_V1\n");
        sb.append("schema_version=").append(schemaVersion).append('\n');
        sb.append("application_id=").append(applicationId).append('\n');
        sb.append("product_name=").append(productName).append('\n');
        sb.append("channel=").append(channel).append('\n');
        sb.append("version_name=").append(versionName).append('\n');
        sb.append("version_code=").append(versionCode).append('\n');
        sb.append("min_supported_version_code=").append(minSupportedVersionCode).append('\n');
        sb.append("release_date=").append(releaseDate).append('\n');
        sb.append("release_notes_sha256=").append(notesSha).append('\n');
        sb.append("min_android_sdk=").append(minAndroidSdk).append('\n');
        sb.append("mandatory=").append(mandatory ? "true" : "false").append('\n');
        sb.append("withdrawn=").append(withdrawn ? "true" : "false").append('\n');
        sb.append("superseded_by=").append(TextUtils.isEmpty(supersededBy) ? "" : supersededBy).append('\n');
        sb.append("expires_at=").append(TextUtils.isEmpty(expiresAt) ? "" : expiresAt).append('\n');
        sb.append("signing_cert_sha256=").append(signingCertSha256).append('\n');

        List<UpdateAsset> sorted = new ArrayList<>(assets);
        Collections.sort(sorted, new Comparator<UpdateAsset>() {
            @Override
            public int compare(UpdateAsset a, UpdateAsset b) {
                int c = a.abi.compareTo(b.abi);
                return c != 0 ? c : a.url.compareTo(b.url);
            }
        });
        for (UpdateAsset a : sorted) {
            sb.append("asset=")
                    .append(a.abi).append('|')
                    .append(a.url).append('|')
                    .append(a.sizeBytes).append('|')
                    .append(a.sha256).append('|')
                    .append(a.minAndroidSdk).append('|')
                    .append(a.versionCode).append('\n');
        }
        sb.append("key_id=").append(TextUtils.isEmpty(keyId) ? "" : keyId).append('\n');
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static String sha256Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
