package com.iturrizaga.fairplay.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral

data class GlassTab(val label: String, val icon: ImageVector)

@Composable
fun FloatingGlassTabBar(
    tabs: List<GlassTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return

    val shape = ConvocadosShapes.Capsule
    val itemGap = ConvocadosSpacing.XxxSmall
    GlassSurface(shape = shape, modifier = modifier.fillMaxWidth(), blur = true) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(5.dp)) {
            val tabWidth = (maxWidth - itemGap * (tabs.size - 1)) / tabs.size
            if (selectedIndex in tabs.indices) {
                val indicatorOffset by animateDpAsState(
                    targetValue = (tabWidth + itemGap) * selectedIndex,
                    label = "Tab indicator"
                )
                Box(Modifier.matchParentSize()) {
                    Box(
                        Modifier
                            .offset(x = indicatorOffset)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .background(Cloud.copy(alpha = 0.09f), shape)
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                                    endY = with(LocalDensity.current) { 12.dp.toPx() }
                                ),
                                shape
                            )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(itemGap)
            ) {
                tabs.forEachIndexed { index, tab ->
                    val selected = index == selectedIndex
                    val color = if (selected) Coral else Cloud.copy(alpha = 0.62f)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(shape)
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { onTabSelected(index) }
                            )
                            .padding(vertical = ConvocadosSpacing.XxSmall),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(itemGap, Alignment.CenterVertically)
                    ) {
                        Icon(tab.icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = color)
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                letterSpacing = 0.sp
                            ),
                            color = color,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlassSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSegmentSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = ConvocadosShapes.Capsule
    Box(modifier = modifier.fillMaxWidth().clip(shape).background(Cloud.copy(alpha = 0.14f))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(3.dp)
        ) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .background(if (selected) Color.White.copy(alpha = 0.20f) else Color.Transparent)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onSegmentSelected(index) }
                        )
                        .padding(horizontal = ConvocadosSpacing.XSmall),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (selected) Cloud else Cloud.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 100)
@Composable
private fun FloatingGlassTabBarPreview() = ComponentPreview {
    FloatingGlassTabBar(
        tabs = listOf(
            GlassTab(stringResource(R.string.ds_tab_matches), Icons.Outlined.SportsSoccer),
            GlassTab(stringResource(R.string.tab_players), Icons.Outlined.Groups),
            GlassTab(stringResource(R.string.tab_profile), Icons.Outlined.Person)
        ),
        selectedIndex = 0,
        onTabSelected = {}
    )
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 100)
@Composable
private fun GlassSegmentedControlPreview() = ComponentPreview {
    GlassSegmentedControl(
        labels = listOf(
            stringResource(R.string.match_filter_upcoming),
            stringResource(R.string.match_filter_history)
        ),
        selectedIndex = 0,
        onSegmentSelected = {}
    )
}
