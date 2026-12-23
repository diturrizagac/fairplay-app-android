package com.iturrizaga.fairplay.ui.screens

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationState
import com.iturrizaga.fairplay.ui.components.ConvocadosBackdrop
import com.iturrizaga.fairplay.ui.components.DetailScaffold
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassDialog
import com.iturrizaga.fairplay.ui.components.GlassSegmentedControl
import com.iturrizaga.fairplay.ui.components.GlassSurface
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.components.SectionHeader
import com.iturrizaga.fairplay.ui.components.formatCallDate
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.FairplayTheme
import com.iturrizaga.fairplay.ui.theme.Midnight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

@Composable
fun MatchCreationScreen(state: MatchCreationState, onAction: (MatchCreationAction) -> Unit) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val dialogContext = LocalActivity.current ?: LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val dateLabel = remember(state.date, locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, "EEEddMMMhm")
        SimpleDateFormat(pattern, locale).format(Date(state.date))
    }

    DetailScaffold(
        title = stringResource(R.string.match_new),
        onBack = { onAction(MatchCreationAction.Cancel) },
        titleStyle = MaterialTheme.typography.titleLarge
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(ConvocadosSpacing.XLarge),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
        ) {
            GlassTextField(
                value = state.name,
                onValueChange = { onAction(MatchCreationAction.SetName(it)) },
                label = stringResource(R.string.create_name),
                leadingIcon = Icons.Outlined.Edit,
                modifier = Modifier.fillMaxWidth()
            )
            GlassSurface(
                shape = ConvocadosShapes.Input,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ConvocadosShapes.Input)
                    .clickable(role = Role.Button) { showDatePicker = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .padding(horizontal = ConvocadosSpacing.Medium, vertical = ConvocadosSpacing.XxSmall),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Aqua)
                    Column {
                        Text(stringResource(R.string.create_date_time), style = MaterialTheme.typography.labelMedium)
                        Text(dateLabel, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            GlassTextField(
                value = state.location,
                onValueChange = { onAction(MatchCreationAction.SetLocation(it)) },
                label = stringResource(R.string.match_creation_location_section),
                leadingIcon = Icons.Outlined.Place,
                modifier = Modifier.fillMaxWidth()
            )
            Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
                SectionHeader(stringResource(R.string.create_type))
                GlassSegmentedControl(
                    labels = MatchType.entries.map { stringResource(it.nameRes) },
                    selectedIndex = state.matchType.ordinal,
                    onSegmentSelected = { onAction(MatchCreationAction.SetMatchType(MatchType.entries[it])) }
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
                val teamCounts = MatchCreationState.allowedNumTeams
                SectionHeader(stringResource(R.string.match_creation_teams_section))
                GlassSegmentedControl(
                    labels = teamCounts.map { stringResource(R.string.create_teams_count, it) },
                    selectedIndex = teamCounts.indexOf(state.numTeams),
                    onSegmentSelected = { onAction(MatchCreationAction.SetNumTeams(teamCounts[it])) }
                )
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)) {
                        Text(stringResource(R.string.create_total_players), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.create_team_capacity, state.matchType.playersPerTeam, state.numTeams),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Cloud.copy(alpha = 0.78f)
                        )
                    }
                    Text(state.maxPlayers.toString(), style = MaterialTheme.typography.displaySmall, color = Aqua)
                }
            }
            state.error?.let { InlineErrorBanner(title = it) }
            PrimaryButton(
                text = stringResource(R.string.matches_create_call),
                onClick = { onAction(MatchCreationAction.Submit) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDatePicker) {
        MatchDateDialog(
            selectedDate = state.date,
            onDismiss = { showDatePicker = false },
            onAccept = { day ->
                showDatePicker = false
                val original = Calendar.getInstance().apply { timeInMillis = state.date }
                TimePickerDialog(
                    dialogContext,
                    { _, hour, minute ->
                        day.set(Calendar.HOUR_OF_DAY, hour)
                        day.set(Calendar.MINUTE, minute)
                        onAction(MatchCreationAction.SetDate(day.timeInMillis))
                    },
                    original.get(Calendar.HOUR_OF_DAY),
                    original.get(Calendar.MINUTE),
                    true
                ).show()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchDateDialog(
    selectedDate: Long,
    onDismiss: () -> Unit,
    onAccept: (Calendar) -> Unit
) {
    val utc = remember { TimeZone.getTimeZone("UTC") }
    val firstDay = remember { Calendar.getInstance().toUtcDay(utc) }
    val selected = remember(selectedDate) {
        Calendar.getInstance().apply { timeInMillis = selectedDate }.toUtcDay(utc)
    }
    val picker = rememberDatePickerState(
        initialSelectedDateMillis = selected.coerceAtLeast(firstDay),
        selectableDates = remember(firstDay) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= firstDay
            }
        }
    )

    GlassDialog(onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            DatePicker(
                state = picker,
                title = {
                    Text(
                        stringResource(R.string.create_select_date),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(
                            start = ConvocadosSpacing.XLarge,
                            end = ConvocadosSpacing.XLarge,
                            top = ConvocadosSpacing.Medium
                        )
                    )
                },
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = Color.Transparent,
                    selectedDayContainerColor = Coral,
                    selectedDayContentColor = Midnight,
                    todayDateBorderColor = Coral,
                    todayContentColor = Coral
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(
                    end = ConvocadosSpacing.Medium,
                    bottom = ConvocadosSpacing.XSmall
                ),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel), color = Cloud) }
                TextButton(
                    enabled = picker.selectedDateMillis != null,
                    onClick = {
                        picker.selectedDateMillis?.let { date ->
                            val utcDate = Calendar.getInstance(utc).apply { timeInMillis = date }
                            val localDate = Calendar.getInstance().apply {
                                clear()
                                set(utcDate.get(Calendar.YEAR), utcDate.get(Calendar.MONTH), utcDate.get(Calendar.DAY_OF_MONTH))
                            }
                            onAccept(localDate)
                        }
                    }
                ) { Text(stringResource(R.string.date_accept)) }
            }
        }
    }
}

private fun Calendar.toUtcDay(utc: TimeZone): Long = Calendar.getInstance(utc).apply {
    clear()
    set(this@toUtcDay.get(Calendar.YEAR), this@toUtcDay.get(Calendar.MONTH), this@toUtcDay.get(Calendar.DAY_OF_MONTH))
}.timeInMillis

internal data class MatchCreationSuccessUi(val date: Long, val location: String, val link: String)

@Composable
internal fun MatchCreationSuccessScreen(
    state: MatchCreationSuccessUi,
    onShare: () -> Unit,
    onOpenMatch: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(
                start = ConvocadosSpacing.XLarge,
                end = ConvocadosSpacing.XLarge,
                top = ConvocadosSpacing.XxLarge * 2,
                bottom = ConvocadosSpacing.XLarge
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
    ) {
        Image(
            painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(104.dp).graphicsLayer {
                scaleX = 1.8f
                scaleY = 1.8f
            }
        )
        Text(
            stringResource(R.string.create_success_heading),
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.create_success_summary, formatCallDate(state.date), state.location),
            style = MaterialTheme.typography.bodyMedium,
            color = Cloud.copy(alpha = 0.78f),
            textAlign = TextAlign.Center
        )
        GlassCard(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(ConvocadosSpacing.Medium),
                horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Link, contentDescription = null, tint = Aqua)
                Column {
                    Text(stringResource(R.string.create_success_link), style = MaterialTheme.typography.labelMedium)
                    Text(state.link, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        PrimaryButton(
            text = stringResource(R.string.create_success_whatsapp),
            onClick = onShare,
            icon = Icons.AutoMirrored.Outlined.Send,
            containerColor = Aqua,
            modifier = Modifier.fillMaxWidth()
        )
        SecondaryGlassButton(
            text = stringResource(R.string.create_success_open),
            onClick = onOpenMatch,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 844)
@Composable
private fun MatchCreationSuccessPreview() {
    FairplayTheme {
        ConvocadosBackdrop {
            MatchCreationSuccessScreen(
                state = MatchCreationSuccessUi(date = 1796952600000L, location = "Lincoln Park", link = "example.com/p/8X2K"),
                onShare = {},
                onOpenMatch = {}
            )
        }
    }
}
