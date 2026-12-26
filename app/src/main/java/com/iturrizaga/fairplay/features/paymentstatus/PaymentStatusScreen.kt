package com.iturrizaga.fairplay.features.paymentstatus

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.Night700
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.components.*

@Composable
fun PaymentStatusScreen(state: PaymentStatusState, onAction: (PaymentStatusAction) -> Unit) {
    val context = LocalContext.current
    val match = state.match
    val data = state.data
    val shareText = if (match != null && data != null) presentReminder(stringResource(R.string.payments_reminder_text), match.name, formatCallDate(match.date), match.location, formatSoles(data.feePerPlayerCents), match.payment?.methods?.firstOrNull()) else ""
    val chooserTitle = stringResource(R.string.payments_reminder_share)
    ConvocadosBackdrop {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAction(PaymentStatusAction.Back) }, enabled = state.marking == null) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.payments_back)) }
                Text(stringResource(R.string.payments_status_title), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = { onAction(PaymentStatusAction.Refresh) }, enabled = state.canRefresh) { Icon(Icons.Outlined.Refresh, stringResource(R.string.payments_refresh)) }
                TextActionButton(stringResource(R.string.payments_edit), { onAction(PaymentStatusAction.Edit) })
            }
            if (state.failed != null) key(state.errorEvent) { InlineErrorBanner(stringResource(if (state.offline) R.string.payments_offline else R.string.payments_status_error), message = stringResource(if (state.conflict) R.string.payments_status_conflict else if (state.offline && data != null) R.string.payments_showing_cached else R.string.payments_error_detail), onRetry = if (state.conflict) null else { { onAction(PaymentStatusAction.Retry) } }) }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (data == null && state.loading != null) {
                    CardSkeleton(Modifier.fillMaxWidth().height(130.dp))
                    repeat(7) { ListRowSkeleton() }
                } else if (data != null) {
                    GlassCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.payments_collected), style = MaterialTheme.typography.labelMedium)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                                Text("S/ ${formatSoles(data.collectedCents)}", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                                Text(" / ${formatSoles(data.courtTotalCents)}", style = MaterialTheme.typography.bodyMedium, color = Cloud.copy(alpha = .65f))
                            }
                            GlassTag(stringResource(R.string.payments_count, data.confirmedCount, data.registeredCount), tone = TagTone.AQUA)
                        }
                        SpotsProgressBar(data.collectedCents, data.courtTotalCents, color = Aqua)
                    } }
                    SectionHeader(stringResource(R.string.payments_players_title))
                    if (data.items.isEmpty()) Text(stringResource(R.string.payments_no_players))
                    else MaterialList { data.items.forEachIndexed { index, item ->
                        val presentation = presentPaymentRow(item)
                        Box {
                            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(enabled = state.marking == null && state.loading == null) { onAction(PaymentStatusAction.Select(item)) }.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Avatar(rosterAvatar(item.name, index).copy(contentDescription = null), Modifier.clearAndSetSemantics { })
                                Spacer(Modifier.width(12.dp))
                                Text(item.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                GlassTag(stringResource(presentation.label), tone = presentation.tone)
                            }
                            DropdownMenu(expanded = state.selected?.playerId == item.playerId, onDismissRequest = { onAction(PaymentStatusAction.Select(null)) }, containerColor = Night700) {
                                if (state.target == null) {
                                    if (presentation.canConfirm) DropdownMenuItem(text = { Text(stringResource(R.string.payments_mark_confirmed)) }, onClick = { onAction(PaymentStatusAction.Choose("confirmed")) })
                                    if (presentation.canSetPending) DropdownMenuItem(text = { Text(stringResource(presentation.pendingLabel)) }, onClick = { onAction(PaymentStatusAction.Choose("pending")) })
                                } else {
                                    Text(stringResource(if (state.target == "pending") presentation.confirmMessage else R.string.payments_paid_confirm), Modifier.padding(16.dp))
                                    DropdownMenuItem(text = { Text(stringResource(R.string.payments_confirm)) }, onClick = { onAction(PaymentStatusAction.Confirm) })
                                    DropdownMenuItem(text = { Text(stringResource(R.string.payments_cancel)) }, onClick = { onAction(PaymentStatusAction.Select(null)) })
                                }
                            }
                        }
                        if (index < data.items.lastIndex) HorizontalDivider()
                    } }
                }
            }
            if (state.pendingCount > 0) PrimaryButton(pluralStringResource(R.plurals.payments_remind, state.pendingCount, state.pendingCount), {
                val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
                context.startActivity(Intent.createChooser(intent, chooserTitle))
            }, Modifier.fillMaxWidth(), enabled = state.canRemind, icon = Icons.Outlined.NotificationsNone)
        }
    }
}
