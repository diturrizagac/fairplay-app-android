package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.MatchType
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationAction
import com.iturrizaga.fairplay.features.matchcreation.MatchCreationState
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.GlassSegmentedControl
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SectionHeader
import com.iturrizaga.fairplay.ui.components.formatShortDateTime
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Midnight
import com.iturrizaga.fairplay.ui.theme.RedCard

@Composable
fun MatchCreationScreen(state: MatchCreationState, onAction: (MatchCreationAction) -> Unit) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    val dateLabel = remember(state.date, locale) {
        if (state.date == 0L) "" else formatShortDateTime(state.date, locale)
    }

    Scaffold(containerColor = Color.Transparent, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onAction(MatchCreationAction.Cancel) }, enabled = !state.isSubmitting) { Icon(Icons.Outlined.Close, stringResource(R.string.common_back)) }
            Text(stringResource(R.string.match_new), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { onAction(MatchCreationAction.Submit()) }, enabled = state.canSubmit) { Text(stringResource(R.string.matches_create), color = if (state.canSubmit) Aqua else Color.Unspecified) }
        }
    }) { padding ->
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
            CreationField(
                placeholder = stringResource(R.string.matches_name_hint),
                value = state.name,
                onValueChange = { onAction(MatchCreationAction.SetName(it)) },
                label = stringResource(R.string.create_name),
                leadingIcon = Icons.Outlined.Edit,
                enabled = !state.isSubmitting,
                error = if (state.nameError) stringResource(R.string.matches_name_error) else null,
                modifier = Modifier.fillMaxWidth()
            )
            val dateTitle = stringResource(R.string.create_date_time)
            val dateValue = dateLabel.ifEmpty { stringResource(R.string.matches_choose_date) }
            Box {
                CreationField(
                    placeholder = "",
                    value = dateValue,
                    onValueChange = {},
                    label = dateTitle,
                    leadingIcon = Icons.Outlined.CalendarMonth,
                    enabled = !state.isSubmitting,
                    error = null,
                    isError = state.dateError,
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics { }
                )
                // The field only shows the value; this layer opens the picker and is what TalkBack reads.
                Box(
                    Modifier.matchParentSize().clip(ConvocadosShapes.Input)
                        .clickable(enabled = !state.isSubmitting, role = Role.Button) { showDatePicker = true }
                        .semantics { contentDescription = "$dateTitle, $dateValue" }
                )
            }
            if (state.dateError) Text(stringResource(R.string.matches_date_error), color = RedCard, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            CreationField(
                placeholder = stringResource(R.string.matches_location_hint),
                value = state.location,
                onValueChange = { onAction(MatchCreationAction.SetLocation(it)) },
                label = stringResource(R.string.match_creation_location_section),
                leadingIcon = Icons.Outlined.Place,
                enabled = !state.isSubmitting,
                error = if (state.locationError) stringResource(R.string.matches_location_error) else null,
                modifier = Modifier.fillMaxWidth()
            )
            Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
                SectionHeader(stringResource(R.string.create_type))
                GlassSegmentedControl(
                    labels = MatchType.entries.map { stringResource(it.nameRes) },
                    selectedIndex = state.typeIndex,
                    onSegmentSelected = { onAction(MatchCreationAction.SetMatchType(MatchType.entries[it])) }
                )
            }
            state.errorTitleRes?.let { title ->
                InlineErrorBanner(title = stringResource(title), message = state.errorDetailRes?.let { stringResource(it) }, onRetry = if (state.canRetry) { { onAction(MatchCreationAction.Retry) } } else null)
            }
            Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
                val teamCounts = MatchCreationState.allowedNumTeams
                SectionHeader(stringResource(R.string.match_creation_teams_section))
                GlassSegmentedControl(
                    labels = teamCounts.map { stringResource(R.string.create_teams_count, it) },
                    selectedIndex = state.teamIndex,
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
                    Text(state.maxPlayers.toString(), style = MaterialTheme.typography.displaySmall, color = Coral)
                }
            }
            PrimaryButton(
                text = stringResource(R.string.matches_create_call),
                onClick = { onAction(MatchCreationAction.Submit()) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                loadingLabel = stringResource(R.string.matches_creating),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDatePicker) {
        MatchDateSheet(state.date, state.matchDates, onDismiss = { showDatePicker = false }, onAccept = {
            onAction(MatchCreationAction.SetDate(it)); showDatePicker = false
        })
    }
}

@Composable
private fun CreationField(value: String, onValueChange: (String) -> Unit, label: String, placeholder: String, leadingIcon: ImageVector, enabled: Boolean, error: String?, modifier: Modifier = Modifier, isError: Boolean = error != null, readOnly: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, readOnly = readOnly, modifier = modifier.heightIn(min = 56.dp), enabled = enabled,
        label = { Text(label) }, placeholder = { Text(placeholder) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null) }, singleLine = true,
        isError = isError,
        supportingText = error?.let { message -> { Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) } },
        shape = ConvocadosShapes.Input,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Midnight.copy(alpha = .65f), unfocusedContainerColor = Midnight.copy(alpha = .65f),
            errorContainerColor = Midnight.copy(alpha = .65f), disabledContainerColor = Midnight.copy(alpha = .65f),
            focusedBorderColor = Aqua, unfocusedBorderColor = Cloud.copy(alpha = .5f), errorBorderColor = RedCard,
            focusedLabelColor = Aqua, unfocusedLabelColor = Cloud.copy(alpha = .75f), errorLabelColor = RedCard,
            errorSupportingTextColor = RedCard, cursorColor = Aqua
        )
    )
}
