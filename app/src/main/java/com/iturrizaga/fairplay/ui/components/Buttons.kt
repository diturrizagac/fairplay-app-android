package com.iturrizaga.fairplay.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Midnight
import com.iturrizaga.fairplay.ui.theme.RedCard

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false,
    containerColor: Color = Coral
) {
    CapsuleButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        loading = loading,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Midnight,
            disabledContainerColor = containerColor.copy(alpha = 0.32f),
            disabledContentColor = Midnight.copy(alpha = 0.60f)
        )
    )
}

@Composable
fun SecondaryGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false
) {
    GlassSurface(
        shape = ConvocadosShapes.Capsule,
        modifier = modifier,
        propagateMinConstraints = true
    ) {
        CapsuleButton(
            text = text,
            onClick = onClick,
            modifier = Modifier,
            enabled = enabled,
            icon = icon,
            loading = loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Cloud,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = Cloud.copy(alpha = 0.38f)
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
    loading: Boolean = false
) {
    CapsuleButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        loading = loading,
        colors = ButtonDefaults.buttonColors(
            containerColor = RedCard.copy(alpha = 0.18f),
            contentColor = RedCard,
            disabledContainerColor = RedCard.copy(alpha = 0.08f),
            disabledContentColor = RedCard.copy(alpha = 0.38f)
        ),
        border = BorderStroke(1.dp, RedCard.copy(alpha = if (enabled) 0.45f else 0.20f))
    )
}

@Composable
private fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    icon: ImageVector?,
    loading: Boolean,
    colors: ButtonColors,
    border: BorderStroke? = null
) {
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier.heightIn(min = 50.dp),
        enabled = enabled,
        shape = ConvocadosShapes.Capsule,
        colors = colors,
        border = border
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = LocalContentColor.current,
                strokeWidth = 2.5.dp
            )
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
fun CreateMatchFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.size(58.dp),
        shape = ConvocadosShapes.Capsule,
        containerColor = Coral,
        contentColor = Midnight
    ) {
        Icon(
            Icons.Filled.Add,
            contentDescription = stringResource(R.string.match_new),
            modifier = Modifier.size(26.dp)
        )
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
