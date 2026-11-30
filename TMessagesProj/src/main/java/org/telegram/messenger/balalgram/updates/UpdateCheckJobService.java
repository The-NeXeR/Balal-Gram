package org.telegram.messenger.balalgram.updates;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

import org.telegram.messenger.Utilities;

/**
 * Battery-respecting JobScheduler task that runs periodic background update checks.
 */
public class UpdateCheckJobService extends JobService {

    public static final int JOB_ID = 73031;

    @Override
    public boolean onStartJob(final JobParameters params) {
        final Context appContext = getApplicationContext();
        Utilities.globalQueue.postRunnable(new Runnable() {
            @Override
            public void run() {
                try {
                    UpdateManager.getInstance(appContext).checkBlocking(false, true);
                } finally {
                    jobFinished(params, false);
                }
            }
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }

    public static void syncSchedule(Context context, UpdatePreferences prefs) {
        if (context == null || prefs == null) {
            return;
        }
        try {
            JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler == null) {
                return;
            }
            if (!prefs.isAutoCheckEnabled()) {
                scheduler.cancel(JOB_ID);
                return;
            }
            long intervalMs = Math.max(6L, prefs.getCheckIntervalHours()) * 60L * 60L * 1000L;
            ComponentName service = new ComponentName(context, UpdateCheckJobService.class);
            JobInfo.Builder builder = new JobInfo.Builder(JOB_ID, service)
                    .setRequiredNetworkType(prefs.isAutoDownloadWifiOnly() ? JobInfo.NETWORK_TYPE_UNMETERED : JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(intervalMs)
                    .setPersisted(true);
            scheduler.schedule(builder.build());
        } catch (Exception ignore) {
        }
    }
}
