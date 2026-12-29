package com.app.thenook.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.app.thenook.data.AppStatus
import com.app.thenook.install.InstallState
import com.app.thenook.ui.theme.NookMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailScreen(
    item: AppUi,
    onBack: () -> Unit,
    onInstall: () -> Unit,
    onOpen: () -> Unit,
) {
    val app = item.app
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(app.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app, size = 72.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            app.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (app.prerelease) {
                            Spacer(Modifier.width(8.dp))
                            BetaTag()
                        }
                    }
                    Text(
                        listOfNotNull(app.category.ifBlank { null }, "v${app.versionName}").joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val size = formatBytes(app.sizeBytes)
                    val updated = app.updatedAt.takeIf { it.isNotBlank() }?.let { "Updated ${formatDate(it)}" }
                    Text(
                        listOfNotNull(size.ifEmpty { null }, updated).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = NookMuted,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(app.tagline, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))

            val unsupported = Build.VERSION.SDK_INT < app.minSdk
            if (unsupported) {
                Text(
                    "Needs Android ${androidName(app.minSdk)} or newer",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            } else {
                AppAction(
                    item = item,
                    onAction = if (item.status == AppStatus.OPEN) onOpen else onInstall,
                    modifier = Modifier.fillMaxWidth(),
                )
                val failed = item.install as? InstallState.Failed
                if (failed != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(failed.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (app.screenshots.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(app.screenshots) { shot ->
                        AsyncImage(
                            model = shot.url,
                            contentDescription = shot.alt,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .height(360.dp)
                                .aspectRatio(9f / 20f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        )
                    }
                }
            }

            if (app.releaseNotes.isNotBlank()) {
                Spacer(Modifier.height(24.dp))
                SectionTitle("What's new in v${app.versionName}")
                Spacer(Modifier.height(8.dp))
                // Shown as plain text; markdown markers from the GitHub release body stay visible.
                Text(app.releaseNotes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle("About")
            app.description.forEach { paragraph ->
                Spacer(Modifier.height(8.dp))
                Text(paragraph, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (app.repo.isNotBlank()) {
                    TextButton(onClick = { context.openUrl(app.repo) }) { Text("GitHub repo") }
                }
                if (app.releaseUrl.isNotBlank()) {
                    TextButton(onClick = { context.openUrl(app.releaseUrl) }) { Text("Release") }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}
