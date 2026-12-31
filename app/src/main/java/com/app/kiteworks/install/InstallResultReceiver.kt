package com.app.kiteworks.install

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat
import com.app.kiteworks.KiteworksApp

class InstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_RESULT) return
        val appId = intent.getStringExtra(EXTRA_APP_ID) ?: return
        val sessionId = intent.getIntExtra(EXTRA_SESSION_ID, -1)
        val installer = (context.applicationContext as KiteworksApp).container.installer
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)?.let { confirm ->
                    context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                installer.onPendingUserAction(appId)
            }
            PackageInstaller.STATUS_SUCCESS -> installer.onResult(appId, sessionId, Outcome.Success)
            PackageInstaller.STATUS_FAILURE_ABORTED -> installer.onResult(appId, sessionId, Outcome.Cancelled)
            else -> {
                val legacy = intent.getIntExtra(EXTRA_LEGACY_STATUS, 0)
                val raw = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                installer.onResult(appId, sessionId, Outcome.Failed(friendlyFailure(legacy, raw)))
            }
        }
    }

    // PackageManager.INSTALL_FAILED_* codes, which are not public API.
    private fun friendlyFailure(legacy: Int, raw: String?): String = when (legacy) {
        -7 -> "Can't update: the installed copy was signed with a different key."
        -25 -> "A newer version is already installed."
        -4 -> "Not enough storage space."
        -111 -> "Install blocked — allow installs from Kiteworks in Settings."
        else -> raw ?: "Install failed"
    }

    companion object {
        // PackageInstaller.EXTRA_LEGACY_STATUS is hidden API; the extra name has been stable since API 21.
        private const val EXTRA_LEGACY_STATUS = "android.content.pm.extra.LEGACY_STATUS"
        const val ACTION_RESULT = "com.app.kiteworks.INSTALL_RESULT"
        const val EXTRA_APP_ID = "app_id"
        const val EXTRA_SESSION_ID = "session_id"
    }
}
