package com.iturrizaga.fairplay.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.ui.theme.*
import com.iturrizaga.fairplay.core.models.MatchStatus

/** Debug-only, deliberately not connected to app navigation. */
@Composable
fun DesignSystemGallery() {
    var alert by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(false) }
    var value by remember { mutableIntStateOf(9) }
    var tab by remember { mutableIntStateOf(0) }
    FairplayTheme {
        ConvocadosBackdrop {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(ConvocadosSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
                Wordmark("Convocados")
                SectionHeader("Surfaces")
                GlassSurface(ConvocadosShapes.Card, Modifier.fillMaxWidth(), blur = true) { Text("Glass", Modifier.padding(ConvocadosSpacing.Medium)) }
                MaterialSurface(Modifier.fillMaxWidth()) { Text("Material", Modifier.padding(ConvocadosSpacing.Medium)) }
                GlassCard(Modifier.fillMaxWidth()) { Text("Card", Modifier.padding(ConvocadosSpacing.Medium)) }
                SectionHeader("Buttons")
                PrimaryButton("Enabled", {}, Modifier.fillMaxWidth(), icon = Icons.Default.Add)
                PrimaryButton("Disabled", {}, Modifier.fillMaxWidth(), enabled = false)
                PrimaryButton("Loading", {}, Modifier.fillMaxWidth(), loading = true)
                SecondaryGlassButton("Secondary", {}, Modifier.fillMaxWidth())
                DestructiveButton("Destructive", {}, Modifier.fillMaxWidth())
                TextActionButton("Text action", {})
                CreateMatchFab({})
                SectionHeader("Fields and selection")
                GlassTextField("Player", {}, "Name", Icons.Default.Add)
                GlassTextField("", {}, "Error", Icons.Default.Add, error = "Required")
                Row { SelectableChip("Off", false, {}); SelectableChip("On", true, {}) }
                Row(horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
                    OptionCard("Off", Icons.Default.Add, false, {}, Modifier.weight(1f))
                    OptionCard("On", Icons.Default.Add, true, {}, Modifier.weight(1f))
                }
                Stepper(value, { value-- }, { value++ }, canDecrease = value > 0)
                GlassSegmentedControl(listOf("One", "Two"), tab, { tab = it })
                FloatingGlassTabBar(listOf(GlassTab("One", Icons.Default.Add), GlassTab("Two", Icons.Default.Add)), tab, { tab = it })
                SectionHeader("Tones and content")
                TagTone.values().forEach { GlassTag(it.name, tone = it); StatusBadge(it.name, it) }
                MatchStatus.values().forEach { StatusChip(it) }
                StatRow("Played", "9")
                StatItem("Wins", "4")
                ErrorText("Error")
                Avatar(AvatarData("DI", Coral))
                AvatarStack(listOf(AvatarData("DI", Coral), AvatarData("MA", Aqua)))
                SpotsProgressBar(9, 10)
                SpotsProgressBar(4, 10, color = Aqua)
                MaterialList { MaterialListRow("Title", subtitle = "Subtitle", showDivider = true); MaterialListRow("Second") }
                InlineErrorBanner("Error", message = "Please try again", onRetry = {})
                EmptyState("No matches", Icons.Default.Add, subtitle = "Create one")
                EmptyState("Error", Icons.Default.Add, isError = true)
                MessageState("Empty", Modifier.height(220.dp))
                MessageState("Error", Modifier.height(220.dp), isError = true)
                LoadingState(Modifier.height(100.dp))
                Skeleton(Modifier.fillMaxWidth().height(20.dp))
                CardSkeleton()
                ListRowSkeleton()
                ConfirmationSnackbar("Saved", {})
                SecondaryGlassButton("Show alert", { alert = true })
                SecondaryGlassButton("Show sheet", { sheet = true })
            }
            if (alert) DesignSystemAlert("Title", "Message", "Confirm", { alert = false }, "Cancel", { alert = false })
            if (sheet) DesignSystemSheet(onDismiss = { sheet = false }) { Text("Sheet", Modifier.padding(ConvocadosSpacing.Large)) }
        }
    }
}

@Preview(widthDp = 390, heightDp = 900)
@Composable
private fun DesignSystemGalleryPreview() { DesignSystemGallery() }
