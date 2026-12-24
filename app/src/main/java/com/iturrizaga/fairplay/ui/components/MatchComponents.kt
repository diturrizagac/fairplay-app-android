package com.iturrizaga.fairplay.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Team
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Dusk
import com.iturrizaga.fairplay.ui.theme.Floodlight
import com.iturrizaga.fairplay.ui.theme.Midnight
import com.iturrizaga.fairplay.ui.theme.RedCard
import java.text.SimpleDateFormat
import java.util.TimeZone
import java.util.Locale
import java.util.Calendar

enum class TagTone(internal val background: Color, internal val foreground: Color = Midnight) {
    GLASS(Cloud.copy(alpha = 0.09f), Cloud),
    CORAL(Coral),
    AQUA(Aqua),
    FLOODLIGHT(Floodlight),
    CLOUD(Cloud),
    ERROR(RedCard)
}

@Composable
fun GlassTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: TagTone = TagTone.GLASS,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .background(tone.background, ConvocadosShapes.Tag)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(11.dp), tint = tone.foreground)
        }
        Text(text, color = tone.foreground, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun StatusBadge(text: String, tone: TagTone, modifier: Modifier = Modifier) {
    GlassTag(text = text, tone = tone, modifier = modifier)
}

data class AvatarData(
    val initials: String,
    val color: Color,
    val contentDescription: String? = null
)

@Composable
fun Avatar(
    data: AvatarData,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp
) {
    val shape = ConvocadosShapes.Capsule
    val label = data.contentDescription
    val accessibility = if (label != null) {
        Modifier.clearAndSetSemantics { contentDescription = label }
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(accessibility)
            .size(size)
            .clip(shape)
            .background(data.color)
            .border(2.dp, Dusk, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = data.initials,
            color = Midnight,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = (size.value * 0.36f).sp),
            maxLines = 1
        )
    }
}

private val rosterAvatarColors = listOf(Coral, Aqua, Floodlight, Cloud)

internal fun rosterAvatar(name: String, index: Int): AvatarData = AvatarData(
    initials = name.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString(""),
    color = rosterAvatarColors[index % rosterAvatarColors.size],
    contentDescription = name
)

@Composable
internal fun formatCallDate(epochMillis: Long, includeTime: Boolean = true, capitalize: Boolean = true): String {
    return formatMatchDate(epochMillis, LocalConfiguration.current.locales[0], includeTime, capitalize)
}

/** "Jueves 8:30 pm", or "Jueves 26 nov" without the time. The locale's own patterns add commas and periods. */
internal fun formatMatchDate(
    epochMillis: Long,
    locale: Locale,
    includeTime: Boolean,
    capitalize: Boolean,
    timeZone: TimeZone = TimeZone.getDefault()
): String {
    val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
    val format = SimpleDateFormat(if (includeTime) "EEEE h:mm" else "EEEE d MMM", locale).apply { this.timeZone = timeZone }
    val period = if (calendar.get(Calendar.AM_PM) == Calendar.AM) " am" else " pm"
    val text = format.format(calendar.time).replace(".", "") + if (includeTime) period else ""
    return if (capitalize) text.replaceFirstChar { it.titlecase(locale) } else text
}

/** "jue 10 dic · 8:30 pm", for form fields. */
internal fun formatShortDateTime(epochMillis: Long, locale: Locale, timeZone: TimeZone = TimeZone.getDefault()): String {
    val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
    val format = SimpleDateFormat("EEE d MMM · h:mm", locale).apply { this.timeZone = timeZone }
    val period = if (calendar.get(Calendar.AM_PM) == Calendar.AM) " am" else " pm"
    return format.format(calendar.time).replace(".", "") + period
}

/** "8:30 pm", without the locale's periods. */
internal fun formatTime(epochMillis: Long, locale: Locale): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = epochMillis }
    return SimpleDateFormat("h:mm", locale).format(calendar.time) + if (calendar.get(Calendar.AM_PM) == Calendar.AM) " am" else " pm"
}

/** Whole amounts have no decimals: "10", "10.50". */
internal fun formatSoles(cents: Int): String =
    if (cents % 100 == 0) (cents / 100).toString() else String.format(Locale.US, "%.2f", cents / 100.0)

@Composable
internal fun MatchScore(teams: List<Team>) {
    val scored = teams.mapNotNull { team -> team.score?.let { team.name to it } }
    if (scored.size == 2) {
        val (home, away) = scored
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(Cloud.copy(alpha = 0.08f), ConvocadosShapes.Tag)
                .padding(ConvocadosSpacing.XSmall),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassTag(home.first, tone = TagTone.CORAL, modifier = Modifier.weight(1f, fill = false))
            Text(stringResource(R.string.matches_score_pair, home.second, away.second), style = MaterialTheme.typography.headlineMedium)
            GlassTag(away.first, tone = TagTone.AQUA, modifier = Modifier.weight(1f, fill = false))
        }
    } else if (scored.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)) {
            scored.forEach { (name, score) ->
                Text(stringResource(R.string.matches_team_score, name, score), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** Pass visible avatars in display order, including an overflow label when needed. */
@Composable
fun AvatarStack(
    avatars: List<AvatarData>,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(-ConvocadosSpacing.XSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        avatars.forEach { Avatar(data = it, size = size) }
    }
}

internal fun spotsProgress(occupied: Int, capacity: Int): Float =
    if (capacity > 0) occupied.coerceIn(0, capacity).toFloat() / capacity else 0f

@Composable
fun SpotsProgressBar(occupied: Int, capacity: Int, modifier: Modifier = Modifier, color: Color = Coral) {
    val progress = spotsProgress(occupied, capacity)
    val shape = ConvocadosShapes.Capsule
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(shape)
            .background(Cloud.copy(alpha = 0.14f))
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f) }
    ) {
        Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(color))
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(LocalConfiguration.current.locales[0]),
        modifier = modifier.semantics { heading() },
        color = Cloud.copy(alpha = 0.60f),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, letterSpacing = 1.2.sp)
    )
}

@Preview(locale = "es-rPE", widthDp = 200, heightDp = 80)
@Composable
private fun GlassTagPreview() = ComponentPreview {
    GlassTag(text = "4.7", icon = Icons.Outlined.StarOutline)
}

@Preview(locale = "es-rPE", widthDp = 200, heightDp = 80)
@Composable
private fun StatusBadgePreview() = ComponentPreview {
    StatusBadge(text = stringResource(R.string.match_status_created), tone = TagTone.AQUA)
}

@Preview(widthDp = 200, heightDp = 110)
@Composable
private fun AvatarPreview() = ComponentPreview {
    Avatar(AvatarData("DI", Coral), size = 42.dp)
}

@Preview(widthDp = 200, heightDp = 80)
@Composable
private fun AvatarStackPreview() = ComponentPreview {
    AvatarStack(
        listOf(
            AvatarData("DI", Coral),
            AvatarData("MA", Aqua),
            AvatarData("JP", Floodlight),
            AvatarData("LU", Cloud),
            AvatarData("+8", Color.White.copy(alpha = 0.28f))
        )
    )
}

@Preview(widthDp = 390, heightDp = 70)
@Composable
private fun SpotsProgressBarPreview() = ComponentPreview { SpotsProgressBar(12, 14) }

@Preview(locale = "es-rPE", widthDp = 260, heightDp = 70)
@Composable
private fun SectionHeaderPreview() = ComponentPreview {
    SectionHeader(stringResource(R.string.auth_title).uppercase())
}
