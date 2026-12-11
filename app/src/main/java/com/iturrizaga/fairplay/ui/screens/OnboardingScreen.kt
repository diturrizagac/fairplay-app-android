package com.iturrizaga.fairplay.ui.screens

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.iturrizaga.fairplay.ui.components.GlassSurface
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.components.SecondaryGlassButton
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.PlayerPosition
import com.iturrizaga.fairplay.core.models.displayName
import com.iturrizaga.fairplay.features.onboarding.OnboardingAction
import com.iturrizaga.fairplay.features.onboarding.OnboardingState
import com.iturrizaga.fairplay.ui.theme.FairplayTheme
import java.text.SimpleDateFormat
import java.util.*

private const val PAGE_COUNT = 3

@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentPage by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        AnimatedContent(
            targetState = currentPage,
            modifier = Modifier.weight(1f),
            label = "onboarding_page"
        ) { page ->
            when (page) {
                0 -> PositionPage(
                    title = stringResource(R.string.onboarding_position_title),
                    subtitle = stringResource(R.string.onboarding_position_subtitle),
                    selected = state.position,
                    allowNone = false,
                    onSelect = { onAction(OnboardingAction.SetPosition(it)) },
                    onNone = {}
                )
                1 -> PositionPage(
                    title = stringResource(R.string.onboarding_secondary_position_title),
                    subtitle = stringResource(R.string.onboarding_secondary_position_subtitle),
                    selected = state.secondaryPosition,
                    allowNone = true,
                    onSelect = { onAction(OnboardingAction.SetSecondaryPosition(it)) },
                    onNone = { onAction(OnboardingAction.SetSecondaryPosition(null)) }
                )
                else -> BirthDatePage(
                    birthDate = state.birthDate,
                    onDateSelected = { onAction(OnboardingAction.SetBirthDate(it)) }
                )
            }
        }

        BottomBar(
            currentPage = currentPage,
            pageCount = PAGE_COUNT,
            canAdvance = currentPage != 0 || state.position != null,
            isLoading = state.isLoading,
            error = state.error,
            onBack = { currentPage-- },
            onNext = { currentPage++ },
            onSubmit = { onAction(OnboardingAction.Submit) }
        )
    }
}

@Composable
private fun PositionPage(
    title: String,
    subtitle: String,
    selected: PlayerPosition?,
    allowNone: Boolean,
    onSelect: (PlayerPosition) -> Unit,
    onNone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(56.dp))

        OnboardingBadge(Icons.Filled.SportsSoccer)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Cloud.copy(alpha = 0.62f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        val positions = PlayerPosition.entries
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            positions.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { position ->
                        PositionCard(
                            position = position,
                            isSelected = selected == position,
                            onTap = { onSelect(position) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        if (allowNone) {
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onNone) {
                Text(
                    text = stringResource(R.string.onboarding_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected == null) Coral else Cloud.copy(alpha = 0.62f)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun OnboardingBadge(icon: ImageVector) {
    GlassSurface(shape = ConvocadosShapes.Capsule, modifier = Modifier.size(88.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(40.dp).align(Alignment.Center),
            tint = Coral
        )
    }
}

@Composable
private fun PositionCard(
    position: PlayerPosition,
    isSelected: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        shape = ConvocadosShapes.Card,
        rimColor = if (isSelected) Coral else Color.White.copy(alpha = 0.22f),
        modifier = modifier
            .heightIn(min = 118.dp)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onTap)
    ) {
        if (isSelected) {
            Box(Modifier.matchParentSize().background(Coral.copy(alpha = 0.22f)))
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(ConvocadosSpacing.Medium),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = position.icon(),
                contentDescription = null,
                tint = if (isSelected) Coral else Aqua,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(ConvocadosSpacing.Large))
            Text(
                text = position.displayName(),
                style = MaterialTheme.typography.titleMedium,
                color = Cloud
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Coral,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(ConvocadosSpacing.Small)
                    .size(22.dp)
            )
        }
    }
}

private fun PlayerPosition.icon(): ImageVector = when (this) {
    PlayerPosition.GOALKEEPER -> Icons.Filled.PanTool
    PlayerPosition.DEFENDER -> Icons.Filled.Shield
    PlayerPosition.MIDFIELDER -> Icons.Filled.SwapHoriz
    PlayerPosition.FORWARD -> Icons.Filled.Bolt
}

@Composable
private fun BirthDatePage(
    birthDate: Long,
    onDateSelected: (Long) -> Unit
) {
    // Dialogs need the Activity as their context: MainActivity overrides LocalContext
    // with a locale-configured context that is not an Activity, which crashes on show().
    val dialogContext = LocalActivity.current ?: LocalContext.current
    val cal = Calendar.getInstance().apply { timeInMillis = birthDate }
    val formatted = remember(birthDate) {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(birthDate))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OnboardingBadge(Icons.Filled.Cake)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.onboarding_birth_date_title),
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.onboarding_birth_date_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Cloud.copy(alpha = 0.62f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        SecondaryGlassButton(
            text = formatted,
            onClick = {
                DatePickerDialog(
                    dialogContext,
                    { _: DatePicker, year, month, day ->
                        val selected = Calendar.getInstance().apply {
                            set(year, month, day, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onDateSelected(selected.timeInMillis)
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).apply {
                    val maxCal = Calendar.getInstance().apply { add(Calendar.YEAR, -13) }
                    datePicker.maxDate = maxCal.timeInMillis
                }.show()
            }
        )
    }
}

@Composable
private fun BottomBar(
    currentPage: Int,
    pageCount: Int,
    canAdvance: Boolean,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = ConvocadosSpacing.XLarge, vertical = ConvocadosSpacing.Medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XSmall)) {
            repeat(pageCount) { index ->
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (index == currentPage) 24.dp else 8.dp)
                        .clip(ConvocadosShapes.Capsule)
                        .background(if (index <= currentPage) Coral else Color.White.copy(alpha = 0.20f))
                )
            }
        }

        if (error != null) {
            InlineErrorBanner(title = error)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small)
        ) {
            if (currentPage > 0) {
                SecondaryGlassButton(
                    text = stringResource(R.string.onboarding_back),
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                )
            }
            if (currentPage < pageCount - 1) {
                PrimaryButton(
                    text = stringResource(R.string.onboarding_next),
                    onClick = onNext,
                    enabled = canAdvance,
                    modifier = Modifier.weight(1f)
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.onboarding_finish),
                    onClick = onSubmit,
                    enabled = !isLoading,
                    loading = isLoading,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    FairplayTheme {
        OnboardingScreen(
            state = OnboardingState(),
            onAction = {}
        )
    }
}
