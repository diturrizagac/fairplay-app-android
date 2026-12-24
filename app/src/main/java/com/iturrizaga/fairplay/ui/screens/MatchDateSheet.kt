package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.features.matchcreation.combineDayAndTime
import com.iturrizaga.fairplay.features.matchcreation.defaultMatchDate
import com.iturrizaga.fairplay.features.matchcreation.firstWeekdayOffset
import com.iturrizaga.fairplay.features.matchcreation.presentCalendarControls
import com.iturrizaga.fairplay.features.matchcreation.presentCalendarDay
import com.iturrizaga.fairplay.ui.components.DesignSystemSheet
import com.iturrizaga.fairplay.ui.components.GlassDialog
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.formatTime
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.DisabledOpacity
import com.iturrizaga.fairplay.ui.theme.FillTertiary
import com.iturrizaga.fairplay.ui.theme.Midnight
import java.text.DateFormat
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

@Composable
internal fun MatchDateSheet(selectedDate: Long, matchDates: List<Long>, onDismiss: () -> Unit, onAccept: (Long) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { System.currentTimeMillis() }
    var month by rememberSaveable { mutableStateOf(firstOfMonth(maxOf(selectedDate, today))) }
    var selected by rememberSaveable { mutableStateOf(selectedDate.takeIf { it != 0L }) }
    var time by rememberSaveable { mutableStateOf(selectedDate.takeIf { it != 0L } ?: defaultMatchDate()) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    val controls = presentCalendarControls(month, today, selected)

    DesignSystemSheet(onDismiss = onDismiss) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = ConvocadosSpacing.Medium).padding(bottom = ConvocadosSpacing.XLarge),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    SimpleDateFormat("LLLL yyyy", locale).format(Date(month)).replaceFirstChar { it.titlecase(locale) },
                    Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.titleLarge
                )
                MonthArrow(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, R.string.create_previous_month, controls.canGoToPreviousMonth) { month = addMonths(month, -1) }
                MonthArrow(Icons.AutoMirrored.Outlined.KeyboardArrowRight, R.string.create_next_month, true) { month = addMonths(month, 1) }
            }
            MonthGrid(month, today, selected, matchDates) { selected = it }
            HorizontalDivider(color = Cloud.copy(alpha = .15f))
            Row(
                Modifier.fillMaxWidth().clip(ConvocadosShapes.Input).clickable(role = Role.Button) { showTime = true }.heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.create_time), Modifier.weight(1f))
                Text(
                    formatTime(time, locale),
                    Modifier.clip(ConvocadosShapes.Tag).background(FillTertiary).padding(horizontal = ConvocadosSpacing.Medium, vertical = ConvocadosSpacing.XSmall),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            PrimaryButton(
                text = stringResource(R.string.create_done), enabled = controls.canConfirm,
                onClick = { selected?.let { onAccept(combineDayAndTime(it, time)) } }, modifier = Modifier.fillMaxWidth()
            )
        }
    }
    if (showTime) MatchTimeDialog(time, onDismiss = { showTime = false }, onAccept = { hour, minute ->
        time = Calendar.getInstance().apply { timeInMillis = time; set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute) }.timeInMillis
        showTime = false
    })
}

@Composable
private fun MonthArrow(icon: ImageVector, label: Int, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(icon, stringResource(label), Modifier.alpha(if (enabled) 1f else DisabledOpacity), tint = Coral)
    }
}

@Composable
private fun MonthGrid(month: Long, today: Long, selected: Long?, matchDates: List<Long>, onSelect: (Long) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val first = Calendar.getInstance().apply { timeInMillis = month }
    val offset = firstWeekdayOffset(month)
    val days = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val weekdays = DateFormatSymbols.getInstance(locale).shortWeekdays
    Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
        repeat(7) { column ->
            Text(
                weekdays[(Calendar.MONDAY - 1 + column) % 7 + 1].take(1).uppercase(locale), Modifier.weight(1f),
                color = Cloud.copy(alpha = .62f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall
            )
        }
    }
    repeat((offset + days + 6) / 7) { week ->
        Row(Modifier.fillMaxWidth()) {
            repeat(7) { column ->
                val day = week * 7 + column - offset + 1
                Box(Modifier.weight(1f).height(48.dp), contentAlignment = Alignment.Center) {
                    if (day in 1..days) {
                        val date = (first.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }.timeInMillis
                        DayCell(day, date, today, selected, matchDates, onSelect)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: Int, date: Long, today: Long, selected: Long?, matchDates: List<Long>, onSelect: (Long) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val state = presentCalendarDay(date, today, selected, matchDates)
    val label = listOfNotNull(
        DateFormat.getDateInstance(DateFormat.FULL, locale).format(Date(date)),
        stringResource(R.string.create_day_today).takeIf { state.isToday },
        stringResource(R.string.create_day_has_match).takeIf { state.hasMatch }
    ).joinToString()
    Box(
        Modifier.fillMaxSize()
            .selectable(selected = state.selected, enabled = !state.isPast, role = Role.RadioButton) { onSelect(date) }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(40.dp).alpha(if (state.isPast) .3f else 1f).then(
                when {
                    state.selected -> Modifier.background(Coral, CircleShape)
                    state.isToday -> Modifier.border(1.5.dp, Aqua, CircleShape)
                    else -> Modifier
                }
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(day.toString(), Modifier.clearAndSetSemantics {}, color = if (state.selected) Midnight else Cloud)
            if (state.hasMatch) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp).size(4.dp).background(if (state.selected) Midnight else Aqua, CircleShape))
        }
    }
}

private fun firstOfMonth(date: Long): Long = Calendar.getInstance().run {
    timeInMillis = date
    val (year, month) = get(Calendar.YEAR) to get(Calendar.MONTH)
    clear()
    set(year, month, 1)
    timeInMillis
}

private fun addMonths(month: Long, count: Int): Long = Calendar.getInstance().run {
    timeInMillis = month
    add(Calendar.MONTH, count)
    timeInMillis
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchTimeDialog(initialDate: Long, onDismiss: () -> Unit, onAccept: (Int, Int) -> Unit) {
    val initial = remember(initialDate) { Calendar.getInstance().apply { timeInMillis = initialDate } }
    val picker = rememberTimePickerState(initialHour = initial.get(Calendar.HOUR_OF_DAY), initialMinute = initial.get(Calendar.MINUTE), is24Hour = false)
    GlassDialog(onDismiss) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            TimePicker(picker)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel), color = Cloud) }
                TextButton(onClick = { onAccept(picker.hour, picker.minute) }) { Text(stringResource(R.string.date_accept)) }
            }
        }
    }
}
