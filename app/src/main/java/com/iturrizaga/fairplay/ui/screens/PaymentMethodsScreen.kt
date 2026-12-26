package com.iturrizaga.fairplay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.features.paymentmethods.*
import com.iturrizaga.fairplay.ui.components.*
import com.iturrizaga.fairplay.ui.theme.*

@Composable
fun PaymentMethodsScreen(state: PaymentMethodsState, onAction: (PaymentMethodsAction) -> Unit) {
    LaunchedEffect(Unit) { onAction(PaymentMethodsAction.OnTask) }
    ConvocadosBackdrop {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAction(PaymentMethodsAction.Back) }, enabled = !state.saving) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.payments_back)) }
                Text(stringResource(R.string.payments_methods_title), style = MaterialTheme.typography.titleLarge)
            }
            if (state.failed != null || state.loadFailed) key(state.errorEvent) { InlineErrorBanner(stringResource(if (state.offline) R.string.payments_offline else if (state.loadFailed) R.string.payments_load_error else R.string.payments_save_error), message = stringResource(if (state.conflict) R.string.payments_methods_conflict else R.string.payments_error_detail), onRetry = if (state.conflict) null else { { onAction(PaymentMethodsAction.Retry) } }) }
            if (state.load != null || (!state.loaded && !state.loadFailed)) { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { Skeleton(Modifier.fillMaxWidth(.65f).height(32.dp)); CardSkeleton(Modifier.fillMaxWidth().height(160.dp)); CardSkeleton(Modifier.fillMaxWidth().height(80.dp)) }; return@Column }
            if (!state.loaded) return@Column
            Text(stringResource(R.string.payments_methods_heading), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.payments_methods_description), color = Cloud.copy(alpha = .78f))
            state.forms.forEach { form ->
                val label = stringResource(form.labelRes)
                Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = Cloud.copy(alpha = .78f))
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.PhoneAndroid, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (form.enabled) stringResource(form.headingRes, label) else stringResource(form.headingRes), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Switch(modifier = Modifier.semantics { contentDescription = label }, checked = form.enabled, onCheckedChange = { onAction(PaymentMethodsAction.Change(form.copy(enabled = it, phoneError = false, nameError = false))) }, enabled = !state.saving, colors = SwitchDefaults.colors(checkedThumbColor = Aqua, checkedTrackColor = Aqua.copy(alpha = .5f)))
                        }
                        if (form.enabled) {
                            PaymentField(form.phone, { onAction(PaymentMethodsAction.Change(form.copy(phone = it.filter(Char::isDigit).take(9), phoneError = false))) }, stringResource(R.string.payments_phone), if (form.phoneError) stringResource(R.string.payments_phone_error) else null, !state.saving, KeyboardType.Phone)
                            PaymentField(form.name, { onAction(PaymentMethodsAction.Change(form.copy(name = it.take(40), nameError = false))) }, stringResource(R.string.payments_name), if (form.nameError) stringResource(R.string.payments_name_error) else null, !state.saving, KeyboardType.Text)
                        }
                    }
                }
            }
            PrimaryButton(stringResource(state.buttonRes), { onAction(PaymentMethodsAction.Save) }, Modifier.fillMaxWidth(), enabled = state.canSave, loading = state.saving, loadingLabel = stringResource(R.string.payments_saving))
        }
    }
}

@Composable
private fun PaymentField(value: String, change: (String) -> Unit, label: String, error: String?, enabled: Boolean, keyboard: KeyboardType) {
    var focused by remember { mutableStateOf(false) }
    OutlinedTextField(value, change, Modifier.fillMaxWidth().heightIn(min = 56.dp).onFocusChanged { focused = it.isFocused }, enabled = enabled, label = { Text(label) }, leadingIcon = { Icon(if (keyboard == KeyboardType.Phone) Icons.Outlined.PhoneAndroid else Icons.Outlined.Person, null) }, singleLine = true, isError = error != null,
        supportingText = { if (error != null) Text(error, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }, visualTransformation = if (keyboard == KeyboardType.Phone && !focused) phoneTransformation else VisualTransformation.None, keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = ConvocadosShapes.Input,
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Midnight.copy(alpha = .65f), unfocusedContainerColor = Midnight.copy(alpha = .65f), errorContainerColor = Midnight.copy(alpha = .65f), disabledContainerColor = Midnight.copy(alpha = .65f), focusedBorderColor = Aqua, unfocusedBorderColor = Cloud.copy(alpha = .5f), errorBorderColor = RedCard, focusedLabelColor = Aqua, unfocusedLabelColor = Cloud.copy(alpha = .75f), errorLabelColor = RedCard, errorSupportingTextColor = RedCard, cursorColor = Aqua))
}

private val phoneTransformation = VisualTransformation { value ->
    val text = value.text.chunked(3).joinToString(" ")
    TransformedText(AnnotatedString(text), object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int = offset + (offset - 1).coerceAtLeast(0) / 3
        override fun transformedToOriginal(offset: Int): Int = (offset - offset / 4).coerceAtMost(value.length)
    })
}
