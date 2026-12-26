package com.iturrizaga.fairplay.features.editprofile

import android.app.DatePickerDialog
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import java.util.TimeZone
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.latestBirthDate
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.ui.components.*
import com.iturrizaga.fairplay.ui.screens.initials
import com.iturrizaga.fairplay.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(state: EditProfileState, onAction: (EditProfileAction) -> Unit) {
    val activity = LocalActivity.current
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onAction(EditProfileAction.Back) }, enabled = state.pending == null) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
            }
            Text(stringResource(R.string.profile_edit), Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = { onAction(EditProfileAction.Save) }, enabled = state.canSave, colors = ButtonDefaults.textButtonColors(contentColor = Aqua)) { Text(stringResource(R.string.profile_save)) }
        }
        if (state.birthDateRejected) InlineErrorBanner(stringResource(R.string.profile_minimum_age))
        if (state.failed != null) InlineErrorBanner(stringResource(R.string.profile_save_failed), message = stringResource(R.string.profile_retry_detail), onRetry = { onAction(EditProfileAction.Retry) })
        state.original?.let { player ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Avatar(AvatarData(initials(player.name), Coral), size = 84.dp)
            }
        }
        val limit = latestBirthDate(System.currentTimeMillis(), TimeZone.getDefault())
        val minimum = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(1920, Calendar.JANUARY, 1)
        }.timeInMillis
        val birth = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = (state.date ?: limit).coerceIn(minimum, limit)
        }
        val openDatePicker: () -> Unit = {
            // The localized context has no window: the platform dialog needs the hosting Activity.
            if (activity != null) DatePickerDialog(activity, { _, year, month, day ->
                val selected = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { clear(); set(year, month, day) }
                onAction(EditProfileAction.SetBirthDate(selected.timeInMillis))
            }, birth.get(Calendar.YEAR), birth.get(Calendar.MONTH), birth.get(Calendar.DAY_OF_MONTH)).apply {
                datePicker.minDate = Calendar.getInstance().apply { clear(); set(1920, Calendar.JANUARY, 1) }.timeInMillis
                datePicker.maxDate = Calendar.getInstance().apply {
                    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = limit }
                    clear()
                    set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
                }.timeInMillis
            }.show()
        }
        val shownDate = state.date?.let { date ->
            SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(date))
        }.orEmpty()
        val dateLabel = stringResource(R.string.profile_birth_date_label)
        Box(Modifier.fillMaxWidth()) {
            OutlinedTextField(value = shownDate, onValueChange = {}, readOnly = true,
                label = { Text(dateLabel) },
                leadingIcon = { Icon(Icons.Outlined.DateRange, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.profile_choose_birth_date)) },
                shape = ConvocadosShapes.Input,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Midnight.copy(alpha = .65f), unfocusedContainerColor = Midnight.copy(alpha = .65f),
                    focusedBorderColor = Aqua, unfocusedBorderColor = Cloud.copy(alpha = .5f),
                    focusedLabelColor = Aqua, unfocusedLabelColor = Cloud.copy(alpha = .75f), cursorColor = Aqua),
                modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.matchParentSize().semantics { contentDescription = "$dateLabel, $shownDate" }.clickable(enabled = state.pending == null, role = Role.Button, onClick = openDatePicker))
        }
        SectionHeader(stringResource(R.string.profile_primary_position))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlayerPosition.entries.forEach { position ->
                SelectableChip(position.displayName(), state.isPrimarySelected(position), { onAction(EditProfileAction.SetPosition(position)) }, enabled = state.pending == null)
            }
        }
        SectionHeader(stringResource(R.string.profile_secondary_position))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectableChip(stringResource(R.string.profile_none), state.isSecondarySelected(null), { onAction(EditProfileAction.SetSecondary(null)) }, enabled = state.pending == null)
            PlayerPosition.entries.forEach { position ->
                SelectableChip(position.displayName(), state.isSecondarySelected(position), { onAction(EditProfileAction.SetSecondary(position)) }, enabled = state.canSelectSecondary(position))
            }
        }
        PrimaryButton(stringResource(R.string.profile_save_changes), { onAction(EditProfileAction.Save) }, Modifier.fillMaxWidth(), enabled = state.canSave, icon = Icons.Outlined.Check, loading = state.pending != null, loadingLabel = stringResource(R.string.profile_saving))
    }
}
