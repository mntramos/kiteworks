package com.app.thenook.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.app.thenook.data.AppEntry
import com.app.thenook.data.AppStatus
import com.app.thenook.install.InstallState
import com.app.thenook.ui.theme.NookMuted
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AppIcon(app: AppEntry, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.24f)).background(MaterialTheme.colorScheme.surfaceContainerHigh),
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
fun BetaTag(modifier: Modifier = Modifier) {
    Text(
        "BETA",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

@Composable
fun AppAction(item: AppUi, onAction: () -> Unit, modifier: Modifier = Modifier) {
    when (val state = item.install) {
        is InstallState.Downloading -> {
            val fraction = if (state.total > 0) (state.bytes.toFloat() / state.total).coerceIn(0f, 1f) else 0f
            Column(modifier) {
                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
                Text("Downloading ${(fraction * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NookMuted)
            }
        }
        InstallState.Verifying -> Text(
            "Verifying download…",
            style = MaterialTheme.typography.labelMedium,
            color = NookMuted,
            modifier = modifier,
        )
        InstallState.AwaitingConfirmation -> Text(
            "Confirm in the dialog",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = modifier,
        )
        null, is InstallState.Failed -> when (item.status) {
            AppStatus.INSTALL -> FilledTonalButton(onClick = onAction, modifier = modifier) {
                Text(if (state is InstallState.Failed) "Retry" else "Install")
            }
            AppStatus.UPDATE -> Button(onClick = onAction, modifier = modifier) {
                Text(if (state is InstallState.Failed) "Retry" else "Update")
            }
            AppStatus.OPEN -> OutlinedButton(onClick = onAction, modifier = modifier) { Text("Open") }
        }
    }
}

fun formatBytes(bytes: Long): String = when {
    bytes <= 0 -> ""
    bytes >= 1_000_000 -> String.format(Locale.ROOT, "%.1f MB", bytes / 1e6)
    else -> String.format(Locale.ROOT, "%.0f KB", bytes / 1e3)
}

fun formatDate(iso: String): String = runCatching {
    DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US).withZone(ZoneOffset.UTC).format(Instant.parse(iso))
}.getOrDefault(iso.take(10))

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
