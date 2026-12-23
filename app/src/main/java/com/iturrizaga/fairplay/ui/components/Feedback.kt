package com.iturrizaga.fairplay.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.RedCard

@Composable
fun EmptyState(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleColor: Color = Cloud.copy(alpha = 0.62f),
    action: (@Composable () -> Unit)? = null,
    isError: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ConvocadosSpacing.Medium),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassSurface(shape = ConvocadosShapes.Capsule, modifier = Modifier.size(110.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp).align(Alignment.Center),
                tint = if (isError) RedCard else Aqua
            )
        }
        Text(
            text = title,
            modifier = Modifier.padding(top = ConvocadosSpacing.Large),
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
            textAlign = TextAlign.Center
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                modifier = Modifier.widthIn(max = 270.dp).padding(top = ConvocadosSpacing.XSmall),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
                color = subtitleColor,
                textAlign = TextAlign.Center
            )
        }
        if (action != null) {
            Box(Modifier.padding(top = ConvocadosSpacing.Large)) { action() }
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun InlineErrorBanner(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
    actionLabel: String? = null
) {
    MaterialSurface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = ConvocadosShapes.Card
    ) {
        Row(
            modifier = Modifier.padding(ConvocadosSpacing.Medium),
            horizontalArrangement = Arrangement.spacedBy(ConvocadosSpacing.Small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = RedCard)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ConvocadosSpacing.XxxSmall)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                if (message != null) {
                    Text(message, color = Cloud.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (onRetry != null) {
                TextButton(onClick = onRetry) { Text(actionLabel ?: stringResource(R.string.ds_retry), color = Aqua) }
            }
        }
    }
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 300)
@Composable
private fun EmptyStatePreview() = ComponentPreview {
    EmptyState(
        title = stringResource(R.string.match_empty_title),
        icon = Icons.Outlined.SportsSoccer,
        subtitle = stringResource(R.string.match_empty_subtitle),
        action = {
            PrimaryButton(text = stringResource(R.string.match_new), onClick = {})
        }
    )
}

@Preview(widthDp = 200, heightDp = 140)
@Composable
private fun LoadingStatePreview() = ComponentPreview { LoadingState() }

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 130)
@Composable
private fun InlineErrorBannerPreview() = ComponentPreview {
    InlineErrorBanner(
        title = stringResource(R.string.profile_delete_account_error_password),
        message = stringResource(R.string.profile_delete_account_error_generic)
    )
}
