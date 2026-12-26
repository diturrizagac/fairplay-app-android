package com.iturrizaga.fairplay.ui.components

import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun MaterialList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    MaterialSurface(modifier = modifier, shape = ConvocadosShapes.List) { Column(content = content) }
}

@Composable
fun MaterialListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showDivider: Boolean = false
) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(horizontal = ConvocadosSpacing.Medium, vertical = ConvocadosSpacing.Small),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                if (subtitle != null) Text(subtitle, color = LabelSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            trailing?.invoke()
        }
        if (showDivider) HorizontalDivider(color = Separator)
    }
}

@Composable
fun SelectableChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, role: Role = Role.RadioButton, enabled: Boolean = true) {
    Box(modifier.alpha(if (enabled) 1f else DisabledOpacity).minimumInteractiveComponentSize().clip(ConvocadosShapes.Tag).background(if (selected) Aqua else FillTertiary)
        .selectable(selected = selected, enabled = enabled, role = role, onClick = onClick)
        .padding(horizontal = ConvocadosSpacing.IconBoxPadding, vertical = ConvocadosSpacing.ChipVertical)) {
        Text(text, color = if (selected) Ink else Label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun OptionCard(title: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = ConvocadosShapes.Card
    Box(modifier.heightIn(min = 118.dp).clip(shape)
        .background(if (selected) OptionSelected else materialSurfaceColor())
        .then(if (selected) Modifier.border(1.dp, Coral, shape) else Modifier)
        .selectable(selected = selected, role = Role.RadioButton, onClick = onClick).padding(ConvocadosSpacing.Medium)) {
        Icon(icon, null, Modifier.align(Alignment.TopStart), tint = if (selected) Coral else Aqua)
        if (selected) Icon(Icons.Default.Check, null, Modifier.align(Alignment.TopEnd), tint = Coral)
        Text(title, Modifier.align(Alignment.BottomStart), style = MaterialTheme.typography.titleSmall, color = Label)
    }
}

@Composable
fun Stepper(value: Int, onDecrease: () -> Unit, onIncrease: () -> Unit, modifier: Modifier = Modifier,
            canDecrease: Boolean = true, canIncrease: Boolean = true) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
        GlassSurface(shape = ConvocadosShapes.Capsule, modifier = Modifier.alpha(if (canDecrease) 1f else DisabledOpacity), blur = true) {
            IconButton(onClick = onDecrease, enabled = canDecrease) {
                Icon(Icons.Default.Remove, stringResource(R.string.ds_decrease), tint = Label)
            }
        }
        Text(value.toString(), modifier = Modifier.widthIn(min = 32.dp), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"))
        GlassSurface(shape = ConvocadosShapes.Capsule, modifier = Modifier.alpha(if (canIncrease) 1f else DisabledOpacity), blur = true, tint = GlassCoral) {
            IconButton(onClick = onIncrease, enabled = canIncrease) {
                Icon(Icons.Default.Add, stringResource(R.string.ds_increase), tint = Ink)
            }
        }
    }
}

@Composable
fun Skeleton(modifier: Modifier = Modifier, shape: Shape = ConvocadosShapes.Tag) {
    val context = LocalContext.current
    val motionEnabled = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
    val sharedProgress = LocalShimmer.current
    val progress = sharedProgress ?: if (motionEnabled) {
        val transition = rememberInfiniteTransition(label = "skeleton")
        transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1300), RepeatMode.Restart), label = "shimmer")
    } else remember { mutableFloatStateOf(0.5f) }
    Box(modifier.clip(shape).drawWithCache {
        onDrawBehind {
        val center = size.width * (progress.value * 2f - 0.5f)
        val brush = Brush.linearGradient(
            colors = listOf(FillTertiary, Fill, FillTertiary),
            start = Offset(center - size.width / 2, 0f), end = Offset(center + size.width / 2, size.height)
        )
        drawRect(brush)
        }
    })
}

@Composable
fun CardSkeleton(modifier: Modifier = Modifier) {
    MaterialSurface(modifier.fillMaxWidth()) {
        Column(Modifier.padding(ConvocadosSpacing.Medium), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
            Skeleton(Modifier.fillMaxWidth(0.6f).height(20.dp))
            Skeleton(Modifier.fillMaxWidth().height(14.dp))
            Skeleton(Modifier.fillMaxWidth(0.8f).height(14.dp))
        }
    }
}

@Composable
fun ListRowSkeleton(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
        Skeleton(Modifier.size(40.dp), shape = ConvocadosShapes.Capsule)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
            Skeleton(Modifier.fillMaxWidth(0.7f).height(14.dp))
            Skeleton(Modifier.fillMaxWidth(0.5f).height(12.dp))
        }
    }
}

/** Pass a new eventKey for each presentation, including repeated messages, to restart the timer. */
@Composable
fun ConfirmationSnackbar(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier, eventKey: Any = message) {
    val latestDismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(message, eventKey) { delay(2000); latestDismiss() }
    Snackbar(modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        containerColor = Night700, contentColor = Label) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Aqua)
            Text(message)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignSystemSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    canDismiss: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val dismissible by rememberUpdatedState(canDismiss)
    ModalBottomSheet(onDismissRequest = onDismiss, modifier = modifier, shape = ConvocadosShapes.Sheet,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { dismissible || it != SheetValue.Hidden }
        ),
        containerColor = Night700, scrimColor = Scrim, content = content)
}

@Preview(widthDp = 390, heightDp = 330)
@Composable
private fun PartsPreview() = ComponentPreview {
    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        MaterialList { MaterialListRow("Title", subtitle = "Subtitle", showDivider = true); ListRowSkeleton() }
        SelectableChip("Selected", true, {})
        OptionCard("Option", Icons.Default.Add, true, {}, Modifier.width(160.dp))
        Stepper(4, {}, {})
    }
}

@Preview(widthDp = 390, heightDp = 400)
@Composable
private fun FeedbackPartsPreview() = ComponentPreview {
    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        CardSkeleton()
        ConfirmationSnackbar(stringResource(R.string.ds_tab_matches), {})
        InlineErrorBanner(stringResource(R.string.ds_retry), onRetry = {})
        Row(horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
            SelectableChip("Off", false, {})
            SelectableChip("On", true, {})
        }
    }
}

@Preview(widthDp = 390, heightDp = 420)
@Composable
private fun SelectionStatesPreview() = ComponentPreview {
    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
        Row { SelectableChip("Off", false, {}); SelectableChip("On", true, {}) }
        Row(horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
            OptionCard("Off", Icons.Default.Add, false, {}, Modifier.weight(1f))
            OptionCard("On", Icons.Default.Add, true, {}, Modifier.weight(1f))
        }
        Stepper(9, {}, {}, canDecrease = false)
        Stepper(10, {}, {}, canIncrease = false)
    }
}
