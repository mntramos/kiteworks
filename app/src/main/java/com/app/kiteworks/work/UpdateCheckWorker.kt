package com.app.kiteworks.work

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.app.kiteworks.MainActivity
import com.app.kiteworks.R
import com.app.kiteworks.KiteworksApp
import com.app.kiteworks.data.AppStatus
import com.app.kiteworks.data.appStatus

class UpdateCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    @SuppressLint("MissingPermission") // guarded by areNotificationsEnabled()
    override suspend fun doWork(): Result {
        val app = applicationContext as KiteworksApp
        app.container.catalog.refresh()
        val catalog = app.container.catalog.apps.value.orEmpty()
        val installed = app.container.installed
        val updates = catalog.filter { appStatus(installed.versionCode(it.packageId), it.versionCode) == AppStatus.UPDATE }
        val notifications = NotificationManagerCompat.from(app)
        if (updates.isEmpty()) {
            notifications.cancel(NOTIFICATION_ID)
            return Result.success()
        }
        if (!notifications.areNotificationsEnabled()) return Result.success()

        val intent = Intent(app, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_UPDATES)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val tap = PendingIntent.getActivity(app, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val title = if (updates.size == 1) "${updates[0].name} has an update" else "${updates.size} updates available"
        val notification = NotificationCompat.Builder(app, KiteworksApp.UPDATES_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(updates.joinToString(", ") { it.name })
            .setContentIntent(tap)
            .setAutoCancel(true)
            .build()
        notifications.notify(NOTIFICATION_ID, notification)
        return Result.success()
    }

    companion object {
        const val NOTIFICATION_ID = 1
        const val WORK_NAME = "update-check"
    }
}
