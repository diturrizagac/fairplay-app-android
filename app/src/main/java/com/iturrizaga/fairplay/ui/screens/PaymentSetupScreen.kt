package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.features.paymentsetup.*
import com.iturrizaga.fairplay.ui.components.*
import com.iturrizaga.fairplay.ui.theme.*

@Composable
fun PaymentSetupScreen(state: PaymentSetupState, onAction: (PaymentSetupAction) -> Unit) {
    ConvocadosBackdrop {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAction(PaymentSetupAction.Back) }, enabled = state.pending == null) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.payments_back)) }
                Text(stringResource(R.string.payments_setup_title), style = MaterialTheme.typography.titleLarge)
            }
            if (state.failed != null || state.loadFailed) key(state.errorEvent) { InlineErrorBanner(stringResource(if (state.offline) R.string.payments_offline else if (state.loadFailed) R.string.payments_load_error else R.string.payments_setup_error), message = stringResource(if (state.conflict) R.string.payments_setup_conflict else R.string.payments_error_detail), onRetry = if (state.conflict) null else { { onAction(PaymentSetupAction.Retry) } }) }
            if (state.loading != null || (!state.loaded && !state.loadFailed)) { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { Skeleton(Modifier.fillMaxWidth(.65f).height(32.dp)); CardSkeleton(Modifier.fillMaxWidth().height(160.dp)); CardSkeleton(Modifier.fillMaxWidth().height(80.dp)) }; return@Column }
            if (!state.loaded) return@Column
            GlassCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        val totalLabel = stringResource(R.string.payments_total)
                        Text(totalLabel, style = MaterialTheme.typography.labelMedium)
                        TextField(state.amount, { onAction(PaymentSetupAction.AmountChanged(it)) }, modifier = Modifier.fillMaxWidth().semantics { contentDescription = totalLabel }, prefix = { Text("S/ ") }, singleLine = true, textStyle = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 40.sp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), enabled = state.pending == null, shape = ConvocadosShapes.Input,
                            isError = state.amountError,
                            supportingText = if (state.amountError) { { Text(stringResource(R.string.payments_amount_error), Modifier.semantics { liveRegion = LiveRegionMode.Polite }) } } else null,
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, disabledContainerColor = Color.Transparent, errorContainerColor = Color.Transparent, errorIndicatorColor = Color.Transparent, errorSupportingTextColor = RedCard, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
                    }
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 8.dp)) {
                        state.match?.let { Text(stringResource(R.string.payments_players, it.maxPlayers), style = MaterialTheme.typography.bodySmall) }
                        state.match?.payment?.feePerPlayerCents?.let { Text(stringResource(R.string.payments_each, formatSoles(it)), color = Aqua, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            Text(stringResource(R.string.payments_where), style = MaterialTheme.typography.labelMedium, color = Cloud.copy(alpha = .78f))
            if (state.methods.isEmpty()) {
                GlassCard(Modifier.fillMaxWidth().clickable(role = Role.Button) { onAction(PaymentSetupAction.ShowPaymentMethods) }) {
                    Column(Modifier.padding(16.dp)) { Text(stringResource(R.string.payments_add), color = Aqua); Text(stringResource(R.string.payments_methods_description)) }
                }
            } else {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column {
                        state.methods.forEachIndexed { index, method ->
                            val presentation = presentSetupMethod(method, state.selected)
                            val label = stringResource(presentation.labelRes)
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.PhoneAndroid, contentDescription = null)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(label)
                                    Text("${method.phone.chunked(3).joinToString(" ")} · ${method.displayName}", style = MaterialTheme.typography.bodySmall, color = Cloud.copy(alpha = .78f))
                                }
                                Switch(
                                    modifier = Modifier.semantics { contentDescription = label },
                                    checked = presentation.selected,
                                    onCheckedChange = { onAction(PaymentSetupAction.Toggle(method.kind)) },
                                    enabled = state.pending == null,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Aqua, checkedTrackColor = Aqua.copy(alpha = .5f))
                                )
                            }
                            if (index < state.methods.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
            Text(stringResource(R.string.payments_legal), style = MaterialTheme.typography.bodySmall, color = Cloud.copy(alpha = .78f))
            PrimaryButton(stringResource(state.buttonRes), { onAction(PaymentSetupAction.SaveAndActivate) }, Modifier.fillMaxWidth(), enabled = state.canSave, loading = state.pending != null, loadingLabel = stringResource(R.string.payments_saving))
        }
    }
}
