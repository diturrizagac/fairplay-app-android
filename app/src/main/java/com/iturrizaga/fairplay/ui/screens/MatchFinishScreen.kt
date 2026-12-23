package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.core.models.Team
import com.iturrizaga.fairplay.features.matchfinish.*
import com.iturrizaga.fairplay.features.teamarrangement.teamLetter
import com.iturrizaga.fairplay.ui.components.*
import com.iturrizaga.fairplay.ui.theme.*

@Composable
fun MatchFinishScreen(state: MatchFinishState, onAction: (MatchFinishAction) -> Unit) {
    val match = state.match ?: return
    Scaffold(containerColor = Color.Transparent, topBar = {
        GlassTopBar { Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onAction(if (state.scorersStep) MatchFinishAction.Back else MatchFinishAction.Cancel) }, enabled = !state.isSubmitting) {
                Icon(if (state.scorersStep) Icons.AutoMirrored.Filled.ArrowBack else Icons.Filled.Close, contentDescription = stringResource(if (state.scorersStep) R.string.common_back else R.string.finish_close))
            }
            Text(stringResource(R.string.finish_title), style = MaterialTheme.typography.headlineSmall)
        } }
    }, bottomBar = {
        if (state.scorersStep) Column(Modifier.navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
            PrimaryButton(text = stringResource(if (state.saveLabel == FinishSaveLabel.SAVING) R.string.finish_saving else R.string.finish_save), onClick = { onAction(MatchFinishAction.Submit()) }, enabled = state.canSubmit, loading = state.isSubmitting, icon = Icons.Filled.Check, modifier = Modifier.fillMaxWidth())
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            state.errorLabel?.let { error -> key(state.errorEventId) {
                InlineErrorBanner(title = stringResource(if (error == FinishErrorLabel.OFFLINE) R.string.finish_offline else R.string.finish_failed), message = stringResource(if (error == FinishErrorLabel.OFFLINE) R.string.finish_offline_detail else R.string.finish_failed_detail), onRetry = { onAction(MatchFinishAction.Retry()) }, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            } }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(2) { index -> Spacer(Modifier.weight(1f).height(4.dp).background(if (index == 0 || index == 1 && state.scorersStep) Coral else Cloud.copy(alpha = .25f), ConvocadosShapes.Capsule)) }
            }
            Text(stringResource(if (state.scorersStep) R.string.finish_scorers else R.string.finish_score_title), style = MaterialTheme.typography.headlineMedium, color = Cloud)
            Text(if (state.scorersStep) stringResource(R.string.finish_scorers_hint) else stringResource(R.string.finish_metadata, formatCallDate(match.date), match.location), color = Cloud.copy(alpha = .7f), style = MaterialTheme.typography.bodyMedium)
            if (!state.scorersStep) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    match.teams.forEachIndexed { index, team ->
                        val name = stringResource(R.string.teams_team, teamLetter(index))
                        GlassCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                GlassTag(name, tone = teamTone(index))
                                Text(state.score(team.id).toString(), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.displayMedium, color = Cloud)
                                CounterButton(Icons.Filled.Remove, stringResource(R.string.finish_decrease, name), state.canDecreaseScore(team.id)) { onAction(MatchFinishAction.SetScore(team.id, state.score(team.id) - 1)) }
                                CounterButton(Icons.Filled.Add, stringResource(R.string.finish_increase, name), state.canIncreaseScore(team.id)) { onAction(MatchFinishAction.SetScore(team.id, state.score(team.id) + 1)) }
                            }
                        }
                    }
                }
                PrimaryButton(text = stringResource(R.string.finish_next), onClick = { onAction(MatchFinishAction.Next) }, modifier = Modifier.fillMaxWidth())
            } else match.teams.forEachIndexed { index, team -> if (state.showScorers(team.id)) ScorerTeam(team, index, state, onAction) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun teamTone(index: Int) = listOf(TagTone.CORAL, TagTone.AQUA, TagTone.FLOODLIGHT, TagTone.CLOUD)[index % 4]

@Composable
private fun ScorerTeam(team: Team, index: Int, state: MatchFinishState, onAction: (MatchFinishAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(pluralStringResource(R.plurals.finish_team_goals, state.score(team.id), stringResource(R.string.teams_team, teamLetter(index)), state.score(team.id)), color = Cloud.copy(alpha = .7f), style = MaterialTheme.typography.labelMedium)
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                team.members.forEach { member ->
                    val value = state.goals(team.id, member.playerId)
                    Row(Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(rosterAvatar(member.playerName, index), size = 34.dp)
                        Text(member.playerName, Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.titleSmall)
                        CounterButton(Icons.Filled.Remove, stringResource(R.string.finish_decrease, member.playerName), state.canDecreaseGoal(team.id, member.playerId)) { onAction(MatchFinishAction.SetGoals(team.id, member.playerId, value - 1)) }
                        Text(value.toString(), Modifier.width(24.dp), textAlign = TextAlign.Center)
                        CounterButton(Icons.Filled.Add, stringResource(R.string.finish_increase, member.playerName), state.canAddGoal(team.id)) { onAction(MatchFinishAction.SetGoals(team.id, member.playerId, value + 1)) }
                    }
                }
            }
        }
        val assigned = state.goalsSum(team.id)
        Text(stringResource(if (state.assignment(team.id) == FinishAssignment.COMPLETE) R.string.finish_assigned else R.string.finish_own_goals, assigned, state.score(team.id)), color = if (state.assignment(team.id) == FinishAssignment.COMPLETE) Cloud.copy(alpha = .7f) else Floodlight, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun CounterButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        GlassSurface(shape = ConvocadosShapes.Capsule, modifier = Modifier.size(34.dp), tint = if (icon == Icons.Filled.Add && enabled) Coral else GlassRegular) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp).align(Alignment.Center), tint = if (icon == Icons.Filled.Add && enabled) Midnight else Cloud.copy(alpha = if (enabled) 1f else .35f))
        }
    }
}
