package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Team
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishAction
import com.iturrizaga.fairplay.features.matchfinish.MatchFinishState
import com.iturrizaga.fairplay.ui.components.GlassCard
import com.iturrizaga.fairplay.ui.components.DetailScaffold
import com.iturrizaga.fairplay.ui.components.ErrorText
import com.iturrizaga.fairplay.ui.components.GlassSurface
import com.iturrizaga.fairplay.ui.components.InlineErrorBanner
import com.iturrizaga.fairplay.ui.components.PrimaryButton
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import androidx.compose.ui.graphics.vector.ImageVector
import com.iturrizaga.fairplay.ui.components.SectionHeader

@Composable
fun MatchFinishScreen(state: MatchFinishState, onAction: (MatchFinishAction) -> Unit) {
    val match = state.match ?: return
    DetailScaffold(title = stringResource(R.string.match_finish_title), onBack = { onAction(MatchFinishAction.Cancel) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Medium)
        ) {
            Text(match.name, style = MaterialTheme.typography.headlineMedium, color = Cloud)
            match.teams.forEach { team -> TeamResultCard(team, state, onAction) }
            if (!state.goalsWithinScores) InlineErrorBanner(title = stringResource(R.string.match_finish_goals_exceed))
            state.error?.let { InlineErrorBanner(title = it) }
            PrimaryButton(
                text = stringResource(R.string.match_finish_submit),
                onClick = { onAction(MatchFinishAction.Submit) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TeamResultCard(team: Team, state: MatchFinishState, onAction: (MatchFinishAction) -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(team.name, style = MaterialTheme.typography.titleMedium, color = Cloud)
            Stepper(
                label = stringResource(R.string.match_finish_score),
                value = state.score(team.id),
                emphasized = true,
                onChange = { onAction(MatchFinishAction.SetScore(team.id, it)) }
            )
            SectionHeader(stringResource(R.string.match_finish_goals_hint))
            team.members.forEach { member ->
                Stepper(
                    label = member.playerName,
                    value = state.goals(team.id, member.playerId),
                    onChange = { onAction(MatchFinishAction.SetGoals(team.id, member.playerId, it)) }
                )
            }
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int, onChange: (Int) -> Unit, emphasized: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = if (emphasized) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = Cloud
        )
        StepperButton(Icons.Filled.Remove, enabled = value > 0) { onChange(value - 1) }
        Text(
            value.toString(),
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center,
            style = if (emphasized) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
            color = Cloud
        )
        StepperButton(Icons.Filled.Add, enabled = true) { onChange(value + 1) }
    }
}

@Composable
private fun StepperButton(icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        GlassSurface(shape = ConvocadosShapes.Capsule, modifier = Modifier.size(34.dp)) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp).align(Alignment.Center),
                tint = Cloud.copy(alpha = if (enabled) 1f else 0.4f)
            )
        }
    }
}
