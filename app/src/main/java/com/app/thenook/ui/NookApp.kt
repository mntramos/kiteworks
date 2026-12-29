package com.app.thenook.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.thenook.data.AppStatus
import com.app.thenook.data.AppEntry

enum class Tab { STORE, UPDATES }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NookApp(vm: StoreViewModel, requestedTab: String?, onTabRequestHandled: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.STORE) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            tab = if (requestedTab == "updates") Tab.UPDATES else Tab.STORE
            detailId = null
            onTabRequestHandled()
        }
    }

    // Asked at launch on Android 13+; if denied, the daily update check just skips the notification.
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LifecycleResumeEffect(Unit) {
        vm.refreshInstalled()
        onPauseOrDispose { }
    }

    val detail = detailId?.let { ui.app(it) }
    if (detail != null) {
        BackHandler { detailId = null }
        AppDetailScreen(
            item = detail,
            onBack = { detailId = null },
            onInstall = { if (ensureInstallPermission(context)) vm.install(detail.app) },
            onOpen = { vm.open(detail.app) },
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("The Nook", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                NavigationBarItem(
                    selected = tab == Tab.STORE,
                    onClick = { tab = Tab.STORE },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Store") },
                )
                NavigationBarItem(
                    selected = tab == Tab.UPDATES,
                    onClick = { tab = Tab.UPDATES },
                    icon = {
                        if (ui.updates.isNotEmpty()) {
                            BadgedBox(badge = { Badge { Text(ui.updates.size.toString()) } }) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                            }
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                        }
                    },
                    label = { Text("Updates") },
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                ui.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                ui.apps.isEmpty() && ui.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Button(onClick = vm::refresh) { Text("Retry") }
                }
                tab == Tab.STORE -> StoreScreen(
                    ui = ui,
                    onRefresh = vm::refresh,
                    onOpenDetail = { detailId = it },
                    onAction = { item -> act(context, vm, item) },
                )
                else -> UpdatesScreen(
                    ui = ui,
                    onOpenDetail = { detailId = it },
                    onAction = { item -> act(context, vm, item) },
                    onUpdateAll = { if (ensureInstallPermission(context)) vm.updateAll() },
                )
            }
        }
    }
}

private fun act(context: Context, vm: StoreViewModel, item: AppUi) {
    when (item.status) {
        AppStatus.INSTALL, AppStatus.UPDATE -> if (ensureInstallPermission(context)) vm.install(item.app)
        AppStatus.OPEN -> vm.open(item.app)
    }
}

private fun ensureInstallPermission(context: Context): Boolean {
    if (context.packageManager.canRequestPackageInstalls()) return true
    context.startActivity(
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")),
    )
    return false
}
