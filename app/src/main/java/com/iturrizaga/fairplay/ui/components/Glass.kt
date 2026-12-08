package com.iturrizaga.fairplay.ui.components

import android.app.ActivityManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.ui.theme.Aqua
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.Dusk
import com.iturrizaga.fairplay.ui.theme.Midnight
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

private val GlassBorder = Color.White.copy(alpha = 0.2f)
private val GlassFallback = Dusk.copy(alpha = 0.78f)
private val GlassTint = Dusk.copy(alpha = 0.55f)
private val GlassShape = RoundedCornerShape(20.dp)

@Stable
data class GlassSettings(val hazeState: HazeState?, val blurAllowed: Boolean)

@Composable
fun rememberBlurAllowed(): Boolean {
    val context = LocalContext.current
    val lowRam = remember(context) {
        context.getSystemService(ActivityManager::class.java)?.isLowRamDevice == true
    }
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !lowRam
}

fun Modifier.glassSurface(
    shape: Shape,
    hazeState: HazeState?,
    blurAllowed: Boolean
): Modifier {
    val base = clip(shape)
    val blurred = if (blurAllowed && hazeState != null) {
        base.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                backgroundColor = Midnight,
                tint = HazeTint(GlassTint),
                blurRadius = 20.dp
            )
        )
    } else {
        base.background(GlassFallback, shape)
    }
    return blurred.border(1.dp, GlassBorder, shape)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .glassSurface(GlassShape, hazeState = null, blurAllowed = false)
    ) {
        content()
    }
}

@Composable
fun GlassTopBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val hazeState = LocalHazeState.current
    val blurAllowed = rememberBlurAllowed()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassSurface(RoundedCornerShape(0.dp), hazeState, blurAllowed)
            .statusBarsPadding()
    ) {
        content()
    }
}

@Composable
fun GlassBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val hazeState = LocalHazeState.current
    val blurAllowed = rememberBlurAllowed()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassSurface(RoundedCornerShape(0.dp), hazeState, blurAllowed)
    ) {
        content()
    }
}

@Composable
fun ConvocadosBackdrop(content: @Composable () -> Unit) {
    val hazeState = remember { HazeState() }
    CompositionLocalProvider(
        LocalHazeState provides hazeState,
        LocalContentColor provides Cloud
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(
                    Brush.verticalGradient(listOf(Midnight, Dusk))
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Aqua.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(Float.POSITIVE_INFINITY, 0f),
                            radius = 900f
                        )
                    )
            )
            content()
        }
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = Coral,
            contentColor = Midnight,
            disabledContainerColor = Coral.copy(alpha = 0.32f),
            disabledContentColor = Midnight.copy(alpha = 0.6f)
        )
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
