package com.app.thenook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.app.thenook.data.AppEntry
import com.app.thenook.install.InstallState
import com.app.thenook.ui.theme.NookMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    ui: StoreUi,
    onRefresh: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onAction: (AppUi) -> Unit,
) {
    PullToRefreshBox(isRefreshing = ui.refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (ui.error != null) {
                item { Text(ui.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
            items(ui.apps, key = { it.app.id }) { item ->
                AppCard(item = item, onClick = { onOpenDetail(item.app.id) }, onAction = { onAction(item) })
            }
        }
    }
}

@Composable
fun AppCard(item: AppUi, onClick: () -> Unit, onAction: () -> Unit, modifier: Modifier = Modifier) {
    val app = item.app
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app, size = 52.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            app.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (app.prerelease) {
                            Spacer(Modifier.width(6.dp))
                            BetaTag()
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        app.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(metaLine(app), style = MaterialTheme.typography.labelSmall, color = NookMuted)
                }
                Spacer(Modifier.width(10.dp))
                AppAction(item, onAction = onAction, modifier = Modifier.width(100.dp))
            }
            val failed = item.install as? InstallState.Failed
            if (failed != null) {
                Spacer(Modifier.height(8.dp))
                Text(failed.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun metaLine(app: AppEntry): String = buildList {
    add("v${app.versionName}")
    add(formatBytes(app.sizeBytes))
    if (app.category.isNotBlank()) add(app.category)
}.filter { it.isNotEmpty() }.joinToString(" · ")
