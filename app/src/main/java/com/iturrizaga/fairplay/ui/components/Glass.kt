package com.iturrizaga.fairplay.ui.components

import android.app.ActivityManager
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.FairplayTheme
import com.iturrizaga.fairplay.ui.theme.Midnight
import com.iturrizaga.fairplay.ui.theme.duskBackground
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

private val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
private val GlassFill = Color.White.copy(alpha = 0.10f)
internal val GlassFallback = Color.White.copy(alpha = 0.18f)
private val GlassRim = Color.White.copy(alpha = 0.22f)
private val GlassHighlight = Color.White.copy(alpha = 0.35f)
private val GlassBlur = HazeStyle(
    backgroundColor = Midnight,
    tints = emptyList(),
    blurRadius = 22.dp,
    noiseFactor = 0f
)

internal fun isGlassBlurAllowed(sdk: Int, lowRam: Boolean): Boolean =
    sdk >= Build.VERSION_CODES.S && !lowRam

@Composable
private fun rememberBlurAllowed(): Boolean {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    return remember(context, isPreview) {
        !isPreview && isGlassBlurAllowed(
            sdk = Build.VERSION.SDK_INT,
            lowRam = context.getSystemService(ActivityManager::class.java)?.isLowRamDevice == true
        )
    }
}

/** Use blur on isolated overlays. Cards and other nested surfaces use the same glass finish. */
@Composable
internal fun GlassSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    blur: Boolean = false,
    rimColor: Color = GlassRim,
    propagateMinConstraints: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val hazeState = LocalHazeState.current
    val rim = Brush.verticalGradient(
        colors = listOf(GlassHighlight, rimColor),
        endY = with(LocalDensity.current) { 8.dp.toPx() }
    )
    val hasBlur = blur && hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, rim, shape),
        propagateMinConstraints = propagateMinConstraints
    ) {
        if (blur && hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val saturation = remember { glassSaturationEffect() }
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { renderEffect = saturation }
                    .hazeEffect(hazeState, GlassBlur) {
                        // Haze 1.2.1 defaults to API 32. Eligible API 31 devices also use RenderEffect.
                        blurEnabled = true
                    }
            )
        }
        Box(Modifier.matchParentSize().background(if (hasBlur) GlassFill else GlassFallback))
        content()
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun glassSaturationEffect(): androidx.compose.ui.graphics.RenderEffect {
    val matrix = ColorMatrix().apply { setSaturation(1.7f) }
    return RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(matrix)).asComposeRenderEffect()
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    GlassSurface(shape = ConvocadosShapes.Card, modifier = modifier) { content() }
}

@Composable
fun GlassTopBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    GlassSurface(
        shape = RectangleShape,
        modifier = modifier.fillMaxWidth(),
        blur = true
    ) {
        Box(Modifier.statusBarsPadding()) { content() }
    }
}

@Composable
fun ConvocadosBackdrop(content: @Composable () -> Unit) {
    val blurAllowed = rememberBlurAllowed()
    val hazeState = if (blurAllowed) remember { HazeState() } else null
    CompositionLocalProvider(
        LocalHazeState provides hazeState,
        LocalContentColor provides Cloud
    ) {
        Box(Modifier.fillMaxSize()) {
            val source = if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier
            Box(Modifier.matchParentSize().then(source).duskBackground())
            content()
        }
    }
}

@Composable
internal fun ComponentPreview(content: @Composable () -> Unit) {
    FairplayTheme {
        ConvocadosBackdrop {
            Box(Modifier.padding(ConvocadosSpacing.Medium)) { content() }
        }
    }
}

@Preview(locale = "es-rPE", widthDp = 390, heightDp = 100)
@Composable
private fun GlassCardPreview() = ComponentPreview {
    GlassCard {
        Text(stringResource(R.string.ds_tab_matches), Modifier.padding(ConvocadosSpacing.Medium))
    }
}
