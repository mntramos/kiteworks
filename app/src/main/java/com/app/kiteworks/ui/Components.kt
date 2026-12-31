package com.app.kiteworks.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.app.kiteworks.R
import com.app.kiteworks.data.AppEntry
import com.app.kiteworks.data.AppStatus
import com.app.kiteworks.install.InstallState
import com.app.kiteworks.ui.theme.KiteworksType
import com.app.kiteworks.ui.theme.LocalKiteworksColors
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AppIcon(app: AppEntry, size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(if (size >= 72.dp) 20.dp else 16.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (app.iconUrl != null) {
            AsyncImage(
                model = app.iconUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
            )
        } else {
            val fontSize = with(LocalDensity.current) { (size * 0.4f).toSp() }
            Text(
                app.name.take(1).uppercase(),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
            )
        }
    }
}

@Composable
fun KiteworksBadge(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    border: Color? = null,
    @DrawableRes iconRes: Int? = null,
    mono: Boolean = false,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .then(if (border != null) Modifier.border(1.dp, border, CircleShape) else Modifier)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = text,
            style = if (mono) KiteworksType.monoSm else MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun VersionBadge(text: String, modifier: Modifier = Modifier) {
    KiteworksBadge(
        text = text,
        modifier = modifier,
        container = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        border = MaterialTheme.colorScheme.outlineVariant,
        mono = true,
    )
}

@Composable
fun KiteworksButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    large: Boolean = false,
    @DrawableRes iconRes: Int? = null,
) {
    val height = if (large) 48.dp else 32.dp
    val horizontal = if (large) 16.dp else 12.dp
    val content: @Composable () -> Unit = {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = LocalContentColor.current,
                modifier = Modifier.size(if (large) 20.dp else 16.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text,
            style = if (large) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    val shape = CircleShape
    val buttonModifier = modifier
        .defaultMinSize(minWidth = 0.dp, minHeight = 0.dp)
        .height(height)
    if (primary) {
        Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = horizontal, vertical = 0.dp),
        ) { content() }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = shape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            ),
            contentPadding = PaddingValues(horizontal = horizontal, vertical = 0.dp),
        ) { content() }
    }
}

@Composable
fun AppAction(
    item: AppUi,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    when (val state = item.install) {
        is InstallState.Downloading -> {
            val fraction = if (state.total > 0) (state.bytes.toFloat() / state.total).coerceIn(0f, 1f) else 0f
            Column(modifier, horizontalAlignment = Alignment.End) {
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainer,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Downloading ${(fraction * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        InstallState.Verifying -> Text(
            "Verifying download…",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
        InstallState.AwaitingConfirmation -> Text(
            "Confirm in the dialog",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = modifier,
        )
        null, is InstallState.Failed -> {
            val label = when {
                state is InstallState.Failed -> "Retry"
                item.status == AppStatus.OPEN -> "Open"
                large && item.status == AppStatus.UPDATE -> "Update to v${item.app.versionName} (${formatBytes(item.app.sizeBytes)})"
                large && item.status == AppStatus.INSTALL -> "Install v${item.app.versionName} (${formatBytes(item.app.sizeBytes)})"
                item.status == AppStatus.INSTALL -> "Install"
                else -> "Update"
            }
            val primary = item.status != AppStatus.OPEN
            if (item.status == AppStatus.OPEN) {
                KiteworksButton(label, onAction, modifier, primary = false, large = large)
            } else {
                KiteworksButton(
                    text = label,
                    onClick = onAction,
                    modifier = modifier,
                    primary = primary,
                    large = large,
                    iconRes = if (large) R.drawable.ic_download else null,
                )
            }
        }
    }
}

@Composable
fun KiteworksHeader(
    repoCount: Int,
    refreshing: Boolean,
    onRefresh: () -> Unit,
) {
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
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorResource(R.color.brand_terracotta)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_deployed_code),
                        contentDescription = null,
                        tint = colorResource(R.color.brand_on_terracotta),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Kiteworks",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        KiteworksBadge(
                            text = "$repoCount repos",
                            container = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            mono = true,
                        )
                    }
                    Text(
                        "github.com/mntramos",
                        style = KiteworksType.monoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .alpha(if (refreshing) 0.5f else 1f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(enabled = !refreshing, onClick = onRefresh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_sync),
                    contentDescription = "Sync GitHub releases",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

fun formatDate(iso: String): String = runCatching {
    DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US).withZone(ZoneOffset.UTC).format(Instant.parse(iso))
}.getOrDefault(iso.take(10))

fun formatShortDate(iso: String): String = runCatching {
    DateTimeFormatter.ofPattern("MMM d", Locale.US).withZone(ZoneOffset.UTC).format(Instant.parse(iso))
}.getOrDefault(iso.take(10))

fun relativeTime(iso: String): String = runCatching {
    val then = Instant.parse(iso)
    val minutes = Duration.between(then, Instant.now()).toMinutes().coerceAtLeast(0)
    when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 24 * 60 -> "${minutes / 60}h ago"
        minutes < 7 * 24 * 60 -> "${minutes / (24 * 60)}d ago"
        else -> formatShortDate(iso)
    }
}.getOrDefault(formatShortDate(iso))

fun formatBytes(bytes: Long): String = when {
    bytes <= 0 -> ""
    bytes >= 1_000_000 -> String.format(Locale.ROOT, "%.1f MB", bytes / 1e6)
    else -> String.format(Locale.ROOT, "%.0f KB", bytes / 1e3)
}

fun metaLine(app: AppEntry): String = listOfNotNull(
    formatBytes(app.sizeBytes).ifEmpty { null },
    app.updatedAt.takeIf { it.isNotBlank() }?.let(::formatShortDate),
).joinToString(" · ")

fun repoPath(app: AppEntry): String = app.repo
    .removePrefix("https://github.com/")
    .removePrefix("http://github.com/")
    .trimEnd('/')

fun repoName(app: AppEntry): String = repoPath(app).substringAfterLast('/')

fun releaseSummary(notes: String): String {
    val lines = notes
        .lineSequence()
        .map { it.trim().trimStart('#', '-', '*', '>', ' ').replace("**", "").replace("`", "").trim() }
        .filter { it.isNotBlank() }
        .toList()
    return (lines.firstOrNull { it.length >= 24 } ?: lines.firstOrNull())
        ?.replace(Regex("\\s+"), " ")
        .orEmpty()
}

fun shortSha(sha: String): String = if (sha.length > 16) "${sha.take(8)}…${sha.takeLast(6)}" else sha

fun androidName(apiLevel: Int): String = when (apiLevel) {
    26 -> "8.0"
    28 -> "9"
    29 -> "10"
    30 -> "11"
    31, 32 -> "12"
    33 -> "13"
    34 -> "14"
    35 -> "15"
    36 -> "16"
    37 -> "17"
    else -> apiLevel.toString()
}

fun Context.openUrl(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
