package com.app.kiteworks.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppStatus { INSTALL, UPDATE, OPEN }

fun appStatus(installedVersionCode: Long?, catalogVersionCode: Long): AppStatus = when {
    installedVersionCode == null -> AppStatus.INSTALL
    catalogVersionCode > installedVersionCode -> AppStatus.UPDATE
    else -> AppStatus.OPEN
}

class InstalledApps(private val context: Context) {
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = refresh()
        }, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    fun refresh() = _revision.update { it + 1 }

    fun versionCode(packageName: String): Long? {
        val pm = context.packageManager
        return try {
            val info = packageInfo(pm, packageName)
            PackageInfoCompat.getLongVersionCode(info)
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
            null
        }
    }

    fun versionName(packageName: String): String? {
        val pm = context.packageManager
        return try {
            packageInfo(pm, packageName).versionName
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
            null
        }
    }

    private fun packageInfo(pm: android.content.pm.PackageManager, packageName: String): android.content.pm.PackageInfo {
        return if (Build.VERSION.SDK_INT >= 33) {
            pm.getPackageInfo(packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(packageName, 0)
        }
    }

    fun open(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }
}
