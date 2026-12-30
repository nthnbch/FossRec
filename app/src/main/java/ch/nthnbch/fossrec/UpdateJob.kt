package ch.nthnbch.fossrec

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import ch.nthnbch.fossrec.data.SettingsRepository
import ch.nthnbch.fossrec.data.UpdateChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Once a day, and only when the automatic check is on: tells the user (once per version) that a newer release exists.
 * Android's own scheduler is enough here, so no library is added.
 */
class UpdateJob : JobService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(LocaleHelper.wrap(newBase))

    override fun onStartJob(params: JobParameters): Boolean {
        val settings = SettingsRepository(this)
        if (!settings.load().updateCheckEnabled) return false
        scope.launch {
            val installed = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull()
            val release = UpdateChecker.latest()
            if (installed != null && release != null && UpdateChecker.isNewer(release.version, installed) && settings.lastUpdateNotified != release.version) {
                // Remembered only once shown: without the permission, it is tried again the next day.
                if (show(release.version)) settings.lastUpdateNotified = release.version
            }
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        scope.cancel()
        return true
    }

    private fun show(version: String): Boolean {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, getString(R.string.settings_section_updates), NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(
            this, NOTIFICATION,
            Intent(this, MainActivity::class.java).putExtra(EXTRA_UPDATE, true).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.notify(
            NOTIFICATION,
            Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_monochrome)
                .setContentTitle(getString(R.string.update_version_available, version))
                .setContentText(getString(R.string.update_notice))
                .setAutoCancel(true)
                .setContentIntent(open)
                .build()
        )
        return true
    }

    companion object {
        const val EXTRA_UPDATE = "update"
        private const val CHANNEL = "new_version"
        private const val NOTIFICATION = 7001
        private const val JOB = 7001

        /** Starts or stops the daily check, following the setting. */
        fun apply(context: Context, enabled: Boolean) {
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (!enabled) scheduler.cancel(JOB)
            else if (scheduler.getPendingJob(JOB) == null) scheduler.schedule(
                JobInfo.Builder(JOB, ComponentName(context, UpdateJob::class.java))
                    .setPeriodic(TimeUnit.DAYS.toMillis(1))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(true)
                    .build()
            )
        }
    }
}
