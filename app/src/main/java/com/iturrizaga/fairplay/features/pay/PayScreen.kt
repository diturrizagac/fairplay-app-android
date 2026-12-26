package com.iturrizaga.fairplay.features.pay

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.components.*

@Composable
fun PayScreen(state: PayState, onAction: (PayAction) -> Unit) {
    val match = state.match ?: return
    val method = state.method ?: return
    val context = LocalContext.current
    val copied = stringResource(R.string.payments_copied)
    val unavailable = stringResource(R.string.payments_wallet_unavailable, method.kind.replaceFirstChar { it.uppercase() })
    DesignSystemSheet(onDismiss = { onAction(PayAction.Back) }, canDismiss = state.pending == null) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.payments_pay_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.payments_match_detail, formatCallDate(match.date), match.location))
            if ((match.payment?.methods?.size ?: 0) > 1) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                match.payment?.methods?.forEach { item -> SelectableChip(item.kind.replaceFirstChar { it.uppercase() }, item.kind == state.selected, { onAction(PayAction.Select(item.kind)) }) }
            }
            Text(stringResource(R.string.payments_amount, formatSoles(match.payment?.feePerPlayerCents ?: 0)), style = MaterialTheme.typography.headlineLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.payments_to, method.kind.replaceFirstChar { it.uppercase() }, method.displayName, formatPaymentPhone(method.phone)), Modifier.clickable { (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("", method.phone)); Toast.makeText(context, copied, Toast.LENGTH_SHORT).show() })
                IconButton(onClick = { (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("", method.phone)); Toast.makeText(context, copied, Toast.LENGTH_SHORT).show() }) { Icon(Icons.Outlined.ContentCopy, stringResource(R.string.payments_copy_number)) }
            }
            if (state.failed != null) key(state.errorEvent) { InlineErrorBanner(stringResource(if (state.offline) R.string.payments_offline else R.string.payments_report_error), message = stringResource(if (state.conflict) R.string.payments_pay_conflict else R.string.payments_error_detail), onRetry = if (state.conflict) null else { { onAction(PayAction.Retry) } }) }
            PrimaryButton(stringResource(R.string.payments_open_wallet, method.kind.replaceFirstChar { it.uppercase() }), {
                val packageName = if (method.kind == "yape") "com.bcp.innovacxion.yapeapp" else "pe.com.interbank.mobilebanking"
                val intent = context.packageManager.getLaunchIntentForPackage(packageName)
                if (intent == null) Toast.makeText(context, unavailable, Toast.LENGTH_LONG).show() else try { context.startActivity(intent) } catch (_: Exception) { Toast.makeText(context, unavailable, Toast.LENGTH_LONG).show() }
            }, Modifier.fillMaxWidth(), enabled = state.canOpenWallet, icon = Icons.Outlined.PhoneAndroid)
            SecondaryGlassButton(stringResource(state.buttonRes), { onAction(PayAction.ReportPaid) }, Modifier.fillMaxWidth(), enabled = state.canReport, loading = state.pending != null, loadingLabel = stringResource(R.string.payments_reporting))
            Text(stringResource(R.string.payments_legal), style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
