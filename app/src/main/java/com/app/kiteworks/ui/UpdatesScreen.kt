package com.app.kiteworks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.app.kiteworks.R
import com.app.kiteworks.data.AppStatus
import com.app.kiteworks.install.InstallState
import com.app.kiteworks.ui.theme.KiteworksType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    ui: StoreUi,
    onRefresh: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onAction: (AppUi) -> Unit,
    onUpdateAll: () -> Unit,
) {
    val updates = ui.updates
    val installed = ui.apps.filter { it.status == AppStatus.OPEN }
    val busy = updates.any { it.install != null && it.install !is InstallState.Failed }

    Column(Modifier.fillMaxSize()) {
        KiteworksHeader(repoCount = ui.apps.size, refreshing = ui.refreshing, onRefresh = onRefresh)
        PullToRefreshBox(isRefreshing = ui.refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
            if (updates.isEmpty() && installed.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_system_update),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Nothing installed yet",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Install an app from Discover and its updates will show up here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (ui.error != null) {
                        item { Text(ui.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                    item {
                        if (updates.isEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Updates Available",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    "All installed APKs match the latest GitHub Releases",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "Updates Available",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        if (updates.size == 1) "1 APK ready from GitHub Releases" else "${updates.size} APKs ready from GitHub Releases",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                KiteworksButton(
                                    text = if (busy) "Updating..." else "Update All",
                                    onClick = onUpdateAll,
                                    enabled = !busy,
                                )
                            }
                        }
                    }
                    items(updates, key = { it.app.id }) { item ->
                        UpdateCard(item = item, onClick = { onOpenDetail(item.app.id) }, onAction = { onAction(item) })
                    }
                    if (installed.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    "Up to Date",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    if (installed.size == 1) "1 installed" else "${installed.size} installed",
                                    style = KiteworksType.monoSm,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        items(installed, key = { "installed-${it.app.id}" }) { item ->
                            InstalledCard(item = item, onClick = { onOpenDetail(item.app.id) }, onAction = { onAction(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateCard(item: AppUi, onClick: () -> Unit, onAction: () -> Unit) {
    val app = item.app
    val shape = RoundedCornerShape(12.dp)
    val summary = releaseSummary(app.releaseNotes)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppIcon(app, size = 48.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    app.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val installedVersion = item.installedVersionName ?: item.installedVersionCode?.toString()
                Text(
                    listOfNotNull(
                        installedVersion?.let { "v$it" },
                        "v${app.versionName}",
                    ).joinToString(" → ") + " · ${formatBytes(app.sizeBytes)}",
                    style = KiteworksType.monoSm,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AppAction(item = item, onAction = onAction, modifier = Modifier.width(92.dp))
        }
        if (summary.isNotBlank()) {
            Text(
                "What's new: $summary",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val failed = item.install as? InstallState.Failed
        if (failed != null) {
            Text(failed.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun InstalledCard(item: AppUi, onClick: () -> Unit, onAction: () -> Unit) {
    val app = item.app
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppIcon(app, size = 48.dp)
        Column(Modifier.weight(1f)) {
            Text(
                app.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val version = item.installedVersionName ?: app.versionName
            val verified = app.updatedAt.takeIf { it.isNotBlank() }?.let { " · Verified ${formatShortDate(it)}" }.orEmpty()
            Text(
                "v$version$verified",
                style = KiteworksType.monoSm,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AppAction(item = item, onAction = onAction, modifier = Modifier.width(84.dp))
    }
}
