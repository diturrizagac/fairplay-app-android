package com.iturrizaga.fairplay.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Cloud
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.Dusk
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.MatchStatus
import java.text.DateFormat
import java.util.Date

fun formatMatchDate(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMillis))

fun formatPerformance(value: Double): String = String.format(java.util.Locale.US, "%.1f", value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScaffold(
    title: String,
    onBack: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    titleStyle: TextStyle = MaterialTheme.typography.headlineSmall,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            GlassTopBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                    Text(title, style = titleStyle)
                }
            }
        },
        bottomBar = bottomBar,
        content = content
    )
}

@Composable
internal fun GlassDialog(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // Dialogs use a separate window and cannot sample the activity's Haze source.
        GlassSurface(
            shape = ConvocadosShapes.Sheet,
            modifier = Modifier.padding(ConvocadosSpacing.Medium)
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .clip(ConvocadosShapes.Sheet)
                .background(Dusk)
        ) { content() }
    }
}

@Composable
fun MessageState(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    isError: Boolean = false
) {
    Box(modifier.fillMaxSize().padding(ConvocadosSpacing.XLarge), contentAlignment = Alignment.Center) {
        EmptyState(
            title = title,
            subtitle = subtitle,
            icon = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.Info,
            isError = isError,
            action = if (actionLabel != null) {
                { SecondaryGlassButton(text = actionLabel, onClick = onAction) }
            } else {
                null
            }
        )
    }
}

@Composable
fun StatusChip(status: MatchStatus) {
    val tone = when (status) {
        MatchStatus.CREATED -> TagTone.AQUA
        MatchStatus.READY -> TagTone.FLOODLIGHT
        MatchStatus.FINISHED -> TagTone.CLOUD
        MatchStatus.CANCELLED, MatchStatus.UNKNOWN -> TagTone.CLOUD
    }
    StatusBadge(text = stringResource(status.nameRes), tone = tone)
}

/** Label and value row for stat lists inside a GlassCard. */
@Composable
fun StatRow(label: String, value: String, modifier: Modifier = Modifier, showDivider: Boolean = true) {
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ConvocadosSpacing.Medium, vertical = ConvocadosSpacing.Small),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Cloud.copy(alpha = 0.62f))
            Text(value, style = MaterialTheme.typography.titleSmall, color = Cloud)
        }
        if (showDivider) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
        }
    }
}

@Composable
fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ErrorText(message: String?, modifier: Modifier = Modifier) {
    if (message != null) {
        Text(
            message,
            modifier = modifier,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/** Android alert with left-aligned copy and end-aligned text actions. */
@Composable
fun DesignSystemAlert(title: String, message: String, confirmLabel: String, onConfirm: () -> Unit,
                      dismissLabel: String, onDismiss: () -> Unit, destructive: Boolean = false) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.width(312.dp),
        shape = ConvocadosShapes.Sheet,
        containerColor = com.iturrizaga.fairplay.ui.theme.Night700,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onConfirm) { Text(confirmLabel, color = if (destructive) com.iturrizaga.fairplay.ui.theme.RedCard else com.iturrizaga.fairplay.ui.theme.Aqua) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text(dismissLabel, color = com.iturrizaga.fairplay.ui.theme.Aqua) } }
    )
}

@androidx.compose.ui.tooling.preview.Preview(widthDp = 390, heightDp = 300)
@Composable
private fun DesignSystemAlertPreview() {
    ComponentPreview { DesignSystemAlert("Title", "Message", "Confirm", {}, "Cancel", {}) }
}
