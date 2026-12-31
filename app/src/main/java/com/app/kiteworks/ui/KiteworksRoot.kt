package com.app.kiteworks.ui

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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.kiteworks.R
import com.app.kiteworks.data.AppStatus
import com.app.kiteworks.install.InstallState

enum class Tab { DISCOVER, UPDATES }

@Composable
fun KiteworksRoot(vm: StoreViewModel, requestedTab: String?, onTabRequestHandled: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.DISCOVER) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            tab = if (requestedTab == "updates") Tab.UPDATES else Tab.DISCOVER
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
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            KiteworksBottomBar(
                selected = tab,
                updateCount = ui.updates.size,
                onSelect = {
                    detailId = null
                    tab = it
                },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (detail != null) {
                AppDetailScreen(
                    item = detail,
                    onBack = { detailId = null },
                    onInstall = { if (ensureInstallPermission(context)) vm.install(detail.app) },
                    onOpen = { vm.open(detail.app) },
                )
            } else when {
                ui.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                ui.apps.isEmpty() && ui.error != null -> Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Couldn't load the catalog",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        ui.error.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    KiteworksButton("Retry", vm::refresh)
                }
                tab == Tab.DISCOVER -> StoreScreen(
                    ui = ui,
                    onRefresh = vm::refresh,
                    onOpenDetail = { detailId = it },
                    onAction = { item -> act(context, vm, item) },
                )
                else -> UpdatesScreen(
                    ui = ui,
                    onRefresh = vm::refresh,
                    onOpenDetail = { detailId = it },
                    onAction = { item -> act(context, vm, item) },
                    onUpdateAll = { if (ensureInstallPermission(context)) vm.updateAll() },
                )
            }
        }
    }
}

@Composable
private fun KiteworksBottomBar(selected: Tab, updateCount: Int, onSelect: (Tab) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceAround,
        ) {
            BottomBarItem(
                label = "Discover",
                iconRes = R.drawable.ic_explore,
                selected = selected == Tab.DISCOVER,
                badgeCount = 0,
                onClick = { onSelect(Tab.DISCOVER) },
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = "Updates",
                iconRes = R.drawable.ic_system_update,
                selected = selected == Tab.UPDATES,
                badgeCount = updateCount,
                onClick = { onSelect(Tab.UPDATES) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    iconRes: Int,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (badgeCount > 0) {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Text(badgeCount.coerceAtMost(99).toString(), style = MaterialTheme.typography.labelSmall)
                    }
                },
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
            }
        } else {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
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
