package com.iturrizaga.fairplay.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Midnight
import com.iturrizaga.fairplay.ui.theme.GlassCoral
import com.iturrizaga.fairplay.ui.theme.GlassRed
import com.iturrizaga.fairplay.ui.theme.DisabledOpacity

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false,
    containerColor: Color = Coral,
    loadingLabel: String = text
) {
    GlassSurface(shape = ConvocadosShapes.Capsule, modifier = modifier.alpha(buttonOpacity(enabled, loading)),
        blur = true, tint = if (containerColor == Coral) GlassCoral else containerColor, propagateMinConstraints = true) {
        CapsuleButton(text, onClick, Modifier, enabled, icon, loading, loadingLabel, false,
            ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Midnight,
                disabledContainerColor = Color.Transparent, disabledContentColor = Midnight))
    }
}

@Composable
fun SecondaryGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false,
    loadingLabel: String = text
) {
    GlassSurface(
        shape = ConvocadosShapes.Capsule,
        modifier = modifier.alpha(buttonOpacity(enabled, loading)),
        blur = true,
        propagateMinConstraints = true
    ) {
        CapsuleButton(
            text = text,
            onClick = onClick,
            modifier = Modifier,
            enabled = enabled,
            icon = icon,
            loading = loading,
            loadingLabel = loadingLabel,
            fadeDisabled = false,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Cloud,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = Cloud
            )
        )
    }
}

@Composable
fun DestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false,
    loadingLabel: String = text
) {
    GlassSurface(shape = ConvocadosShapes.Capsule, modifier = modifier.alpha(buttonOpacity(enabled, loading)),
        blur = true, tint = GlassRed, propagateMinConstraints = true) {
        CapsuleButton(text, onClick, Modifier, enabled, icon, loading, loadingLabel, false,
            ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Cloud,
                disabledContainerColor = Color.Transparent, disabledContentColor = Cloud))
    }
}

internal fun buttonOpacity(enabled: Boolean, loading: Boolean): Float =
    if (!enabled && !loading) DisabledOpacity else 1f

internal fun isButtonInteractive(enabled: Boolean, loading: Boolean): Boolean = enabled && !loading

@Composable
private fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    icon: ImageVector?,
    loading: Boolean,
    loadingLabel: String,
    fadeDisabled: Boolean = true,
    colors: ButtonColors
) {
    val state = stringResource(if (loading) R.string.ds_loading else R.string.ds_disabled)
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp)
            .alpha(if (fadeDisabled) buttonOpacity(enabled, loading) else 1f)
            .semantics { if (loading || !enabled) stateDescription = state },
        enabled = isButtonInteractive(enabled, loading),
        shape = ConvocadosShapes.Capsule,
        colors = colors
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = LocalContentColor.current,
                strokeWidth = 2.5.dp
            )
            Spacer(Modifier.width(ConvocadosSpacing.XSmall))
            Text(loadingLabel, style = MaterialTheme.typography.labelLarge)
        } else {
            icon?.let {
                Icon(it, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(ConvocadosSpacing.XSmall))
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun TextActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp), enabled = enabled) {
        Text(text, color = Aqua.copy(alpha = if (enabled) 1f else DisabledOpacity))
    }
}

@Composable
fun CreateMatchFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassSurface(shape = ConvocadosShapes.Capsule, modifier = modifier.size(58.dp), blur = true, tint = GlassCoral) {
        FloatingActionButton(onClick = onClick, modifier = Modifier.matchParentSize(),
            shape = ConvocadosShapes.Capsule, containerColor = Color.Transparent, contentColor = Midnight,
            elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp)) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.match_new), modifier = Modifier.size(26.dp))
        }
    }
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 100)
@Composable
private fun PrimaryButtonPreview() = ComponentPreview {
    PrimaryButton(stringResource(R.string.auth_login_button), {})
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 100)
@Composable
private fun SecondaryGlassButtonPreview() = ComponentPreview {
    SecondaryGlassButton(stringResource(R.string.signup_title), {})
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 100)
@Composable
private fun DestructiveButtonPreview() = ComponentPreview {
    DestructiveButton(stringResource(R.string.profile_delete_account), {})
}

@Preview(locale = "es-rPE", widthDp = 120, heightDp = 110)
@Composable
private fun CreateMatchFabPreview() = ComponentPreview { CreateMatchFab({}) }

@Preview(widthDp = 390, heightDp = 240)
@Composable
private fun ButtonStatesPreview() = ComponentPreview {
    androidx.compose.foundation.layout.Column {
        PrimaryButton(stringResource(R.string.auth_login_button), {}, enabled = false)
        PrimaryButton(stringResource(R.string.auth_login_button), {}, loading = true, loadingLabel = stringResource(R.string.ds_loading))
        TextActionButton(stringResource(R.string.ds_retry), {})
    }
}
