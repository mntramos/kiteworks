package com.app.kiteworks.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.app.kiteworks.R
import com.app.kiteworks.data.AppStatus
import com.app.kiteworks.install.InstallState
import com.app.kiteworks.ui.theme.KiteworksType
import com.app.kiteworks.ui.theme.LocalKiteworksColors

@Composable
fun AppDetailScreen(
    item: AppUi,
    onBack: () -> Unit,
    onInstall: () -> Unit,
    onOpen: () -> Unit,
) {
    val app = item.app
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DetailHeader(
            repo = repoPath(app),
            onBack = onBack,
            onShare = { context.shareText(app.releaseUrl.ifBlank { app.repo }) },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        AppIcon(app, size = 80.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                app.name,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                app.tagline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val extras = LocalKiteworksColors.current
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KiteworksBadge(
                                    text = "Signed APK",
                                    container = extras.successContainer,
                                    contentColor = extras.onSuccessContainer,
                                    iconRes = R.drawable.ic_verified,
                                )
                                VersionBadge("v${app.versionName}")
                                if (app.prerelease) {
                                    KiteworksBadge(
                                        text = "Pre-release",
                                        container = extras.warningContainer,
                                        contentColor = extras.onWarningContainer,
                                    )
                                }
                            }
                        }
                    }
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
                            onAction = { if (item.status == AppStatus.OPEN) onOpen() else onInstall() },
                            modifier = Modifier.fillMaxWidth(),
                            large = true,
                        )
                        val failed = item.install as? InstallState.Failed
                        if (failed != null) {
                            Text(failed.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                ApkAttributes(app)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "GitHub Releases",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                val extras = LocalKiteworksColors.current
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        "v${app.versionName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    KiteworksBadge(
                                        text = if (app.prerelease) "Pre-release" else "Latest",
                                        container = if (app.prerelease) extras.warningContainer else extras.successContainer,
                                        contentColor = if (app.prerelease) extras.onWarningContainer else extras.onSuccessContainer,
                                    )
                                }
                                Text(
                                    listOfNotNull(
                                        app.updatedAt.takeIf { it.isNotBlank() }?.let(::formatShortDate),
                                        app.apkUrl.substringAfterLast('/').ifBlank { null },
                                    ).joinToString(" · "),
                                    style = KiteworksType.monoSm,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                formatBytes(app.sizeBytes),
                                style = KiteworksType.monoSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (app.releaseNotes.isNotBlank()) {
                            ReleaseNotes(app.releaseNotes)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "SHA256: ${shortSha(app.sha256)}",
                                style = KiteworksType.monoSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                                        clipboard?.setPrimaryClip(ClipData.newPlainText("SHA-256", app.sha256))
                                        Toast.makeText(context, "SHA-256 copied for verification", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_content_copy),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    "Verify SHA-256",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            if (app.screenshots.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Screenshots",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(app.screenshots) { shot ->
                                AsyncImage(
                                    model = shot.url,
                                    contentDescription = shot.alt,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .height(340.dp)
                                        .aspectRatio(9f / 20f)
                                        .clip(shape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
                                )
                            }
                        }
                    }
                }
            }

            if (app.description.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "About",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        app.description.forEach { paragraph ->
                            Text(
                                paragraph,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (app.repo.isNotBlank() || app.releaseUrl.isNotBlank()) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (app.repo.isNotBlank()) {
                            KiteworksButton(
                                text = "GitHub repo",
                                onClick = { context.openUrl(app.repo) },
                                primary = false,
                                iconRes = R.drawable.ic_code,
                            )
                        }
                        if (app.releaseUrl.isNotBlank()) {
                            KiteworksButton(
                                text = "Release",
                                onClick = { context.openUrl(app.releaseUrl) },
                                primary = false,
                                iconRes = R.drawable.ic_open_in_new,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailHeader(repo: String, onBack: () -> Unit, onShare: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to App Catalog",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                repo,
                style = KiteworksType.monoSm,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(onClick = onShare),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Share release link",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun ApkAttributes(app: com.app.kiteworks.data.AppEntry) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ApkAttribute("Min SDK", "Android ${androidName(app.minSdk)}", Modifier.weight(1f))
        Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outlineVariant))
        ApkAttribute("APK Size", formatBytes(app.sizeBytes).ifEmpty { "—" }, Modifier.weight(1f))
        Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outlineVariant))
        ApkAttribute(
            "Updated",
            app.updatedAt.takeIf { it.isNotBlank() }?.let(::formatShortDate) ?: "—",
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun ApkAttribute(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            value,
            style = KiteworksType.monoMd,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private sealed interface ReleaseLine {
    data class Heading(val text: String) : ReleaseLine
    data class Bullet(val text: String) : ReleaseLine
    data class Paragraph(val text: String) : ReleaseLine
}

private fun parseReleaseNotes(notes: String): List<ReleaseLine> {
    val result = mutableListOf<ReleaseLine>()
    notes.lineSequence().forEach { raw ->
        val line = raw.trim()
        if (line.isEmpty() || line == "---" || line == "___" || line.startsWith("```")) return@forEach
        val clean = line.replace("**", "").replace("`", "").trim()
        when {
            clean.startsWith("#") -> result += ReleaseLine.Heading(clean.trimStart('#').trim())
            clean.startsWith("- ") || clean.startsWith("* ") -> result += ReleaseLine.Bullet(clean.drop(2).trim())
            else -> result += ReleaseLine.Paragraph(clean)
        }
    }
    return result
}

@Composable
private fun ReleaseNotes(notes: String) {
    val lines = remember(notes) { parseReleaseNotes(notes) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { line ->
            when (line) {
                is ReleaseLine.Heading -> Text(
                    line.text,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 2.dp),
                )
                is ReleaseLine.Bullet -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        line.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
                is ReleaseLine.Paragraph -> Text(
                    line.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun Context.shareText(text: String) {
    if (text.isBlank()) return
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { startActivity(Intent.createChooser(send, null)) }
}
