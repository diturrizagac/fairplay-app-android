package com.iturrizaga.fairplay.ui.screens

import android.app.DatePickerDialog
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.latestBirthDate
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction
import com.iturrizaga.fairplay.features.onboarding.canContinue
import com.iturrizaga.fairplay.features.onboarding.OnboardingState
import com.iturrizaga.fairplay.features.onboarding.PROFILE_MINIMUM_AGE
import com.iturrizaga.fairplay.features.onboarding.PROFILE_OFFLINE
import com.iturrizaga.fairplay.ui.components.ConvocadosBackdrop
import com.iturrizaga.fairplay.ui.components.GlassSurface
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SectionHeader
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

private const val STEP_COUNT = 2

@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onAction: (OnboardingAction) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = step == 1 && !state.isLoading) { step = 0 }

    Box(modifier = modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = ConvocadosSpacing.XLarge, vertical = ConvocadosSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
    ) {
        AnimatedContent(targetState = step, modifier = Modifier.weight(1f), label = "onboarding_step") { page ->
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (page > 0) step = 0 else onExit() }, enabled = !state.isLoading) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back)
                        )
                    }
                    Text(
                        text = stringResource(R.string.onboarding_step_number, page + 1, STEP_COUNT),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = ConvocadosSpacing.XSmall)
                    )
                }
                if (page > 0) state.error?.let { error ->
                    val offline = error == PROFILE_OFFLINE
                    if (error == PROFILE_MINIMUM_AGE) {
                        InlineErrorBanner(title = stringResource(R.string.profile_minimum_age))
                    } else InlineErrorBanner(
                        title = stringResource(if (offline) R.string.access_offline else R.string.access_profile_failed),
                        message = stringResource(if (offline) R.string.access_offline_profile else R.string.access_retry_detail),
                        onRetry = { onAction(OnboardingAction.Submit) }
                    )
                }
                StepProgress(page)
                Text(
                    text = stringResource(if (page == 0) R.string.onboarding_where else R.string.onboarding_about_you),
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = stringResource(
                        if (page == 0) R.string.onboarding_position_detail else R.string.onboarding_profile_visibility
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Cloud.copy(alpha = 0.78f)
                )
                if (page == 0) {
                    PrimaryPositions(state.position) { position ->
                        onAction(OnboardingAction.SetPosition(position))
                        if (position == state.secondaryPosition) {
                            onAction(OnboardingAction.SetSecondaryPosition(null))
                        }
                    }
                } else {
                    SecondaryPositions(state.position, state.secondaryPosition) {
                        onAction(OnboardingAction.SetSecondaryPosition(it))
                    }
                    BirthDateField(state.birthDate) { onAction(OnboardingAction.SetBirthDate(it)) }
                }
            }
        }
        PrimaryButton(
            text = stringResource(if (step == 0) R.string.onboarding_next else R.string.onboarding_start_playing),
            onClick = { if (step == 0) step = 1 else onAction(OnboardingAction.Submit) },
            enabled = state.canContinue(step),
            loading = state.isLoading,
            loadingLabel = stringResource(R.string.access_saving),
            icon = if (step == 0) null else Icons.Filled.Check,
            modifier = Modifier.fillMaxWidth()
        )
    }
        if (state.accountCreatedEvent != null) {
            com.iturrizaga.fairplay.ui.components.ConfirmationSnackbar(
                message = stringResource(R.string.access_account_created),
                onDismiss = { onAction(OnboardingAction.DismissAccountCreated) },
                // Above the button, so it does not take its taps.
                modifier = Modifier.align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = ConvocadosSpacing.XLarge, end = ConvocadosSpacing.XLarge, bottom = 88.dp),
                eventKey = state.accountCreatedEvent
            )
        }
    }
}

@Composable
private fun StepProgress(page: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        Row(horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
            repeat(STEP_COUNT) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(ConvocadosSpacing.XxSmall)
                        .background(
                            if (index <= page) Coral else Cloud.copy(alpha = 0.22f),
                            ConvocadosShapes.Capsule
                        )
                )
            }
        }
    }
}

@Composable
private fun PrimaryPositions(selected: PlayerPosition?, onSelect: (PlayerPosition) -> Unit) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
    ) {
        PlayerPosition.entries.chunked(2).forEach { positions ->
            Row(horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)) {
                positions.forEach { position ->
                    val isSelected = position == selected
                    GlassSurface(
                        shape = ConvocadosShapes.Card,
                        rimColor = if (isSelected) Coral else Cloud.copy(alpha = 0.22f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 118.dp)
                            .clip(ConvocadosShapes.Card)
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = { onSelect(position) }
                            )
                    ) {
                        if (isSelected) Box(Modifier.matchParentSize().background(Coral.copy(alpha = 0.22f)))
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
                            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Large)
                        ) {
                            Icon(
                                imageVector = position.icon(),
                                contentDescription = null,
                                tint = if (isSelected) Coral else Aqua,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(position.positionLabel(), style = MaterialTheme.typography.titleMedium)
                        }
                        if (isSelected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = Coral,
                                modifier = Modifier.align(Alignment.TopEnd).padding(ConvocadosSpacing.Small)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SecondaryPositions(
    primary: PlayerPosition?,
    selected: PlayerPosition?,
    onSelect: (PlayerPosition?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        SectionHeader(stringResource(R.string.onboarding_secondary_position_title).uppercase())
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)
        ) {
            val positions = listOf(null) + PlayerPosition.entries.filter { it != primary }
            positions.forEach { position ->
                val isSelected = position == selected
                GlassSurface(
                    shape = ConvocadosShapes.Capsule,
                    modifier = Modifier.clip(ConvocadosShapes.Capsule).selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(position) }
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .then(if (isSelected) Modifier.background(Aqua) else Modifier)
                            .padding(horizontal = ConvocadosSpacing.Small),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = position?.positionLabel() ?: stringResource(R.string.onboarding_none),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) Midnight else Cloud
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BirthDateField(birthDate: Long?, onDateSelected: (Long) -> Unit) {
    val activity = LocalActivity.current
    val birth = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        if (birthDate != null) timeInMillis = birthDate else add(Calendar.YEAR, -25)
    }
    val today = Calendar.getInstance()
    val hasHadBirthday = today.get(Calendar.MONTH) > birth.get(Calendar.MONTH) ||
        (today.get(Calendar.MONTH) == birth.get(Calendar.MONTH) &&
            today.get(Calendar.DAY_OF_MONTH) >= birth.get(Calendar.DAY_OF_MONTH))
    val age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR) - if (hasHadBirthday) 0 else 1
    val locale = LocalConfiguration.current.locales[0]
    val dateLabel = stringResource(R.string.onboarding_birth_date_title)
    val formattedDate = birthDate?.let {
        SimpleDateFormat("dd/MM/yyyy", locale).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(it))
    }
        ?: stringResource(R.string.access_choose_date)

    Column(verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
        SectionHeader(stringResource(R.string.onboarding_age_label).uppercase())
        GlassSurface(
            shape = ConvocadosShapes.Input,
            modifier = Modifier.fillMaxWidth().clip(ConvocadosShapes.Input).clickable(role = Role.Button) {
                // The platform dialog needs the hosting Activity; without one, opening it would crash.
                val host = activity ?: return@clickable
                DatePickerDialog(
                    host,
                    { _, year, month, day ->
                        val selected = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            clear()
                            set(year, month, day)
                        }
                        onDateSelected(selected.timeInMillis)
                    },
                    birth.get(Calendar.YEAR),
                    birth.get(Calendar.MONTH),
                    birth.get(Calendar.DAY_OF_MONTH)
                ).apply {
                    val limit = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                        timeInMillis = latestBirthDate(System.currentTimeMillis(), TimeZone.getDefault())
                    }
                    datePicker.minDate = Calendar.getInstance().apply {
                        clear()
                        set(1920, Calendar.JANUARY, 1)
                    }.timeInMillis
                    datePicker.maxDate = Calendar.getInstance().apply {
                        clear()
                        set(limit.get(Calendar.YEAR), limit.get(Calendar.MONTH), limit.get(Calendar.DAY_OF_MONTH))
                    }.timeInMillis
                }.show()
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = ConvocadosSpacing.Medium, vertical = ConvocadosSpacing.XxSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Aqua)
                Column {
                    Text(dateLabel, style = MaterialTheme.typography.labelMedium)
                    Text(formattedDate, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        if (birthDate != null) Text(
            stringResource(R.string.onboarding_age, age),
            style = MaterialTheme.typography.bodyMedium,
            color = Aqua
        )
    }
}

@Composable
private fun PlayerPosition.positionLabel() =
    stringResource(if (this == PlayerPosition.MIDFIELDER) R.string.onboarding_midfield else nameRes)

private fun PlayerPosition.icon(): ImageVector = when (this) {
    PlayerPosition.GOALKEEPER -> Icons.Filled.PanTool
    PlayerPosition.DEFENDER -> Icons.Filled.Shield
    PlayerPosition.MIDFIELDER -> Icons.Filled.Shuffle
    PlayerPosition.FORWARD -> Icons.Filled.Bolt
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingScreenPreview() {
    FairplayTheme {
        ConvocadosBackdrop {
            OnboardingScreen(state = OnboardingState(position = PlayerPosition.FORWARD), onAction = {}, onExit = {})
        }
    }
}
