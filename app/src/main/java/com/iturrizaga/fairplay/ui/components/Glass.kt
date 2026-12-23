package com.iturrizaga.fairplay.ui.components

import android.app.ActivityManager
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iturrizaga.fairplay.R
import com.iturrizaga.fairplay.ui.theme.GlassCoral
import com.iturrizaga.fairplay.ui.theme.Coral
import com.iturrizaga.fairplay.ui.theme.GlassRimColor
import com.iturrizaga.fairplay.ui.theme.GlassHighlightColor
import com.iturrizaga.fairplay.ui.theme.Cloud
import com.iturrizaga.fairplay.ui.theme.ConvocadosShapes
import com.iturrizaga.fairplay.ui.theme.ConvocadosSpacing
import com.iturrizaga.fairplay.ui.theme.FairplayTheme
import com.iturrizaga.fairplay.ui.theme.Midnight
import com.iturrizaga.fairplay.ui.theme.Night700
import com.iturrizaga.fairplay.ui.theme.GlassRegular
import com.iturrizaga.fairplay.ui.theme.MaterialRegular
import com.iturrizaga.fairplay.ui.theme.MaterialUltrathin
import com.iturrizaga.fairplay.ui.theme.MaterialThin
import com.iturrizaga.fairplay.ui.theme.MaterialThick
import com.iturrizaga.fairplay.ui.theme.duskBackground
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

internal val LocalShimmer = staticCompositionLocalOf<State<Float>?> { null }

private val LocalInsideSurface = staticCompositionLocalOf { false }
private val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
internal fun surfaceFill(blurRequested: Boolean, blurAvailable: Boolean, nested: Boolean, tint: Color): Color =
    if (blurRequested && blurAvailable && !nested) tint
    else if (tint == GlassCoral) Coral
    else if (tint == GlassRegular || tint in MaterialThickness.entries.map { it.color }) Night700
    else tint.compositeOver(Night700)
internal val GlassFallback = Night700
private val GlassRim = GlassRimColor
private val GlassHighlight = GlassHighlightColor
private val GlassBlur = HazeStyle(
    backgroundColor = Midnight,
    tints = emptyList(),
    blurRadius = 14.dp,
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
    tint: Color = GlassRegular,
    propagateMinConstraints: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val hazeState = LocalHazeState.current
    val rim = Brush.verticalGradient(
        colors = listOf(GlassHighlight, rimColor),
        endY = with(LocalDensity.current) { 8.dp.toPx() }
    )
    val nested = LocalInsideSurface.current
    val hasBlur = hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val canSample = blur && hasBlur && !nested
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, rim, shape),
        propagateMinConstraints = propagateMinConstraints
    ) {
        if (canSample && hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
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
        Box(Modifier.matchParentSize().background(surfaceFill(blur, hasBlur, nested, tint)))
        CompositionLocalProvider(LocalInsideSurface provides true) { content() }
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun glassSaturationEffect(): androidx.compose.ui.graphics.RenderEffect {
    val matrix = ColorMatrix().apply { setSaturation(1.7f) }
    return RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(matrix)).asComposeRenderEffect()
}

@Composable
internal fun materialSurfaceColor(): Color = surfaceFill(false, LocalHazeState.current != null, LocalInsideSurface.current, MaterialRegular)

enum class MaterialThickness(internal val color: Color, internal val blur: androidx.compose.ui.unit.Dp) {
    ULTRATHIN(MaterialUltrathin, 10.dp), THIN(MaterialThin, 16.dp),
    REGULAR(MaterialRegular, 24.dp), THICK(MaterialThick, 32.dp)
}

/** Content surface sampling the backdrop without stacking effects inside another surface. */
@Composable
fun MaterialSurface(
    modifier: Modifier = Modifier,
    shape: Shape = ConvocadosShapes.Card,
    thickness: MaterialThickness = MaterialThickness.REGULAR,
    content: @Composable BoxScope.() -> Unit
) {
    val hazeState = LocalHazeState.current
    val nested = LocalInsideSurface.current
    val available = hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val canSample = available && !nested
    val color = surfaceFill(true, available, nested, thickness.color)
    Box(modifier.clip(shape)) {
        if (canSample && hazeState != null) {
            Box(Modifier.matchParentSize().hazeEffect(hazeState, HazeStyle(
                backgroundColor = Midnight, tints = emptyList(), blurRadius = thickness.blur, noiseFactor = 0f
            )) { blurEnabled = true })
        }
        Box(Modifier.matchParentSize().background(color))
        CompositionLocalProvider(LocalInsideSurface provides true) { content() }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    MaterialSurface(shape = ConvocadosShapes.Card, modifier = modifier) { content() }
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
    val context = LocalContext.current
    val motionEnabled = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
    val shimmer = if (motionEnabled) {
        rememberInfiniteTransition(label = "skeleton").animateFloat(0f, 1f,
            infiniteRepeatable(tween(1300), RepeatMode.Restart), label = "shimmer")
    } else remember { mutableFloatStateOf(0.5f) }
    val blurAllowed = rememberBlurAllowed()
    val hazeState = if (blurAllowed) remember { HazeState() } else null
    CompositionLocalProvider(
        LocalHazeState provides hazeState,
        LocalShimmer provides shimmer,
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
