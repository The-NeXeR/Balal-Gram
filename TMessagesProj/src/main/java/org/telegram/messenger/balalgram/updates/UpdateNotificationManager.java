package org.telegram.messenger.balalgram.updates;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.LaunchActivity;

/**
 * Displays deduplicated Android notifications when a verified BalalGram update is available.
 */
public final class UpdateNotificationManager {

    public static final String ACTION_OPEN_BALAL_UPDATES = "org.telegram.messenger.ACTION_OPEN_BALAL_UPDATES";
    private static final String CHANNEL_ID = "balal_updates";
    private static final int NOTIFICATION_ID = 73032;

    private UpdateNotificationManager() {
    }

    public static void notifyUpdateAvailable(Context context, UpdatePreferences prefs, UpdateManifest manifest) {
        if (context == null || prefs == null || manifest == null) {
            return;
        }
        if (!prefs.isNotificationsEnabled()) {
            return;
        }
        if (prefs.getLastNotifiedVersionCode() >= manifest.versionCode) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null || !NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return;
        }
        ensureChannel(nm);

        Intent intent = new Intent(context, LaunchActivity.class);
        intent.setAction(ACTION_OPEN_BALAL_UPDATES);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, NOTIFICATION_ID, intent, piFlags);

        String title = LocaleController.getString(R.string.BalalUpdateNotificationTitle);
        String body = LocaleController.formatString(R.string.BalalUpdateNotificationText, manifest.versionName);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.notification)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        nm.notify(NOTIFICATION_ID, builder.build());
        prefs.setLastNotifiedVersionCode(manifest.versionCode);
    }

    private static void ensureChannel(NotificationManager nm) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel existing = nm.getNotificationChannel(CHANNEL_ID);
            if (existing == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        LocaleController.getString(R.string.BalalUpdatesTitle),
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                nm.createNotificationChannel(channel);
            }
        }
    }
}
