package com.iturrizaga.fairplay.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationState
import com.iturrizaga.fairplay.ui.components.DetailScaffold
import com.iturrizaga.fairplay.ui.components.ErrorText
import com.iturrizaga.fairplay.ui.components.formatMatchDate
import java.util.Calendar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassSegmentedControl
import com.iturrizaga.fairplay.ui.components.GlassSurface
import com.iturrizaga.fairplay.ui.components.GlassTextField
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SectionHeader
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing

@Composable
fun MatchCreationScreen(state: MatchCreationState, onAction: (MatchCreationAction) -> Unit) {
    // Dialogs need the Activity as their context (see BirthDatePage in OnboardingScreen).
    val dialogContext = LocalActivity.current ?: LocalContext.current

    fun pickDateTime() {
        val calendar = Calendar.getInstance().apply { timeInMillis = state.date }
        DatePickerDialog(dialogContext, { _, year, month, day ->
            TimePickerDialog(dialogContext, { _, hour, minute ->
                calendar.set(year, month, day, hour, minute, 0)
                onAction(MatchCreationAction.SetDate(calendar.timeInMillis))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }

    DetailScaffold(title = stringResource(R.string.match_creation_title), onBack = { onAction(MatchCreationAction.Cancel) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
        ) {
            GlassTextField(
                value = state.name,
                onValueChange = { onAction(MatchCreationAction.SetName(it)) },
                label = stringResource(R.string.match_creation_name_section),
                leadingIcon = Icons.Outlined.Edit,
                modifier = Modifier.fillMaxWidth()
            )
            Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxSmall)) {
                SectionHeader(stringResource(R.string.match_creation_datetime_section))
                GlassSurface(
                    shape = ConvocadosShapes.Input,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { pickDateTime() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = ConvocadosSpacing.Medium).heightIn(min = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Cloud.copy(alpha = 0.70f))
                        Text(formatMatchDate(state.date), style = MaterialTheme.typography.bodyLarge, color = Cloud)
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
                SectionHeader(stringResource(R.string.match_creation_type_section))
                GlassSegmentedControl(
                    labels = MatchType.entries.map { stringResource(it.nameRes) },
                    selectedIndex = MatchType.entries.indexOf(state.matchType),
                    onSegmentSelected = { onAction(MatchCreationAction.SetMatchType(MatchType.entries[it])) }
                )
                SectionHeader(
                    stringResource(R.string.match_creation_teams_section),
                    modifier = Modifier.padding(top = ConvocadosSpacing.XSmall)
                )
                GlassSegmentedControl(
                    labels = MatchCreationState.allowedNumTeams.map { it.toString() },
                    selectedIndex = MatchCreationState.allowedNumTeams.indexOf(state.numTeams),
                    onSegmentSelected = { onAction(MatchCreationAction.SetNumTeams(MatchCreationState.allowedNumTeams[it])) }
                )
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(ConvocadosSpacing.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
                ) {
                    Icon(Icons.Outlined.Groups, contentDescription = null, tint = Aqua)
                    Text(
                        stringResource(R.string.match_creation_max_players, state.maxPlayers),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Cloud
                    )
                }
            }
            state.error?.let { InlineErrorBanner(title = it) }
            PrimaryButton(
                text = stringResource(R.string.match_creation_create_button),
                onClick = { onAction(MatchCreationAction.Submit) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
