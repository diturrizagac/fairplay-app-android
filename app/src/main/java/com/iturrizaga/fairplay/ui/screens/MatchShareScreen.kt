package com.iturrizaga.fairplay.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.features.matchshare.*
import com.iturrizaga.fairplay.ui.components.*
import com.iturrizaga.fairplay.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MatchShareContent(state: MatchShareState, onAction: (MatchShareAction) -> Unit) {
    val match = state.match ?: return
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val copied = stringResource(R.string.matches_link_copied)
    val created = stringResource(R.string.create_created_toast)
    LaunchedEffect(state.createdEvent) { if (state.createdEvent != null) { snackbar.showSnackbar(created); onAction(MatchShareAction.DismissCreated) } }
    LaunchedEffect(state.copyEvent) { if (state.copyEvent > 0) { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar(copied) } }
    val copy = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.create_success_link), match.shareUrl))
        onAction(MatchShareAction.CopyLink)
    }
    Scaffold(containerColor = Color.Transparent, snackbarHost = {
        SnackbarHost(snackbar) { ConfirmationSnackbar(it.visuals.message, it::dismiss, Modifier.padding(ConvocadosSpacing.Medium)) }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 64.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Canvas(Modifier.size(104.dp)) {
                val radius = size.minDimension * .43f
                drawCircle(Aqua, radius, center = Offset(size.width * .56f, size.height * .56f))
                drawCircle(Coral, radius, center = Offset(size.width * .48f, size.height * .48f))
                drawLine(Midnight, Offset(size.width * .28f, size.height * .48f), Offset(size.width * .43f, size.height * .63f), strokeWidth = size.width * .12f, cap = StrokeCap.Round)
                drawLine(Midnight, Offset(size.width * .43f, size.height * .63f), Offset(size.width * .72f, size.height * .29f), strokeWidth = size.width * .12f, cap = StrokeCap.Round)
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.create_success_heading), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(stringResource(R.string.create_success_summary, formatCallDate(match.date), match.location), textAlign = TextAlign.Center, color = Cloud.copy(alpha = .78f))
            Spacer(Modifier.height(8.dp))
            GlassCard(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = copy)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.create_success_link).uppercase(), style = MaterialTheme.typography.labelMedium, color = Cloud.copy(alpha = .78f))
                        Text(match.shareUrl.removePrefix("https://"), style = MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = copy) { Icon(Icons.Outlined.ContentCopy, stringResource(R.string.matches_copy_link), tint = Aqua) }
                }
            }
            PrimaryButton(stringResource(R.string.create_success_whatsapp), onClick = {
                val config = Configuration(context.resources.configuration).apply { setLocale(Locale("es", "PE")) }
                val spanish = context.createConfigurationContext(config)
                val date = SimpleDateFormat("EEEE d MMMM, h:mm a", Locale("es", "PE")).format(Date(match.date))
                val message = spanish.getString(R.string.matches_share_text, match.name, date, match.location, match.shareUrl)
                val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, message)
                try { context.startActivity(Intent(intent).setPackage("com.whatsapp")) }
                catch (_: ActivityNotFoundException) { context.startActivity(Intent.createChooser(intent, null)) }
                onAction(MatchShareAction.Share)
            }, icon = Icons.AutoMirrored.Outlined.Send, modifier = Modifier.fillMaxWidth())
            SecondaryGlassButton(stringResource(R.string.create_success_open), onClick = { onAction(MatchShareAction.ShowMatchCall) }, modifier = Modifier.fillMaxWidth())
        }
    }
}
