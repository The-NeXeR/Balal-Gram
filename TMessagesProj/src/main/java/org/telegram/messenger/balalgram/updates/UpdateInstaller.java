package org.telegram.messenger.balalgram.updates;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.core.content.FileProvider;

import java.io.File;

/**
 * Hands off verified update APKs to Android's supported package installer flow.
 */
public final class UpdateInstaller {

    public enum HandoffOutcome {
        LAUNCHED_INSTALLER,
        NEEDS_UNKNOWN_SOURCES_PERMISSION,
        INVALID_FILE,
        ERROR
    }

    public interface PlatformInstaller {
        boolean canRequestPackageInstalls(Context context);
        Uri getContentUri(Context context, File apkFile);
        void launchIntent(Context context, Intent intent);
    }

    private UpdateInstaller() {
    }

    public static PlatformInstaller androidPlatform() {
        return new PlatformInstaller() {
            @Override
            public boolean canRequestPackageInstalls(Context context) {
                if (Build.VERSION.SDK_INT >= 26) {
                    return context.getPackageManager().canRequestPackageInstalls();
                }
                return true;
            }

            @Override
            public Uri getContentUri(Context context, File apkFile) {
                return FileProvider.getUriForFile(context, context.getPackageName() + ".provider", apkFile);
            }

            @Override
            public void launchIntent(Context context, Intent intent) {
                if (!(context instanceof Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                context.startActivity(intent);
            }
        };
    }

    public static HandoffOutcome installVerifiedApk(Context context, File verifiedApk, PlatformInstaller platform) {
        if (context == null || verifiedApk == null || !verifiedApk.exists() || !verifiedApk.isFile()) {
            return HandoffOutcome.INVALID_FILE;
        }
        try {
            if (!platform.canRequestPackageInstalls(context)) {
                return HandoffOutcome.NEEDS_UNKNOWN_SOURCES_PERMISSION;
            }
            Uri contentUri = platform.getContentUri(context, verifiedApk);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(contentUri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true);
            platform.launchIntent(context, intent);
            return HandoffOutcome.LAUNCHED_INSTALLER;
        } catch (Exception e) {
            return HandoffOutcome.ERROR;
        }
    }

    public static Intent buildUnknownSourcesSettingsIntent(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
            intent.setData(Uri.parse("package:" + context.getPackageName()));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            return intent;
        }
        return null;
    }
}
