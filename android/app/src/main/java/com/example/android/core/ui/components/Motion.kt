package com.example.android.core.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

object Motion {
    const val FADE_DURATION_MS = 220
    const val TAB_FADE_OUT_DURATION_MS = 90
    const val TAB_FADE_IN_DURATION_MS = 180
    const val TAB_FADE_IN_DELAY_MS = 90
    const val COUNT_UP_DURATION_MS = 800
    const val SHIMMER_DURATION_MS = 1200

    val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val FastOutSlowIn = FastOutSlowInEasing
    val Linear = LinearEasing
}

private var cachedIsReducedMotion: Boolean? = null
private val reducedMotionLock = Any()

@Composable
fun rememberIsReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        cachedIsReducedMotion ?: synchronized(reducedMotionLock) {
            cachedIsReducedMotion ?: try {
                val isZero = Settings.Global.getFloat(
                    context.applicationContext.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                ) == 0f
                cachedIsReducedMotion = isZero
                isZero
            } catch (_: Exception) {
                cachedIsReducedMotion = false
                false
            }
        }
    }
}

val LocalShimmerProgress = staticCompositionLocalOf { 0f }

@Composable
fun ProvideShimmerProgress(
    content: @Composable () -> Unit
) {
    val isReducedMotion = rememberIsReducedMotion()
    if (isReducedMotion) {
        CompositionLocalProvider(LocalShimmerProgress provides 0f) {
            content()
        }
    } else {
        val transition = rememberInfiniteTransition(label = "SharedShimmerTransition")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = Motion.SHIMMER_DURATION_MS, easing = Motion.Linear),
                repeatMode = RepeatMode.Restart
            ),
            label = "SharedShimmerProgress"
        )
        CompositionLocalProvider(LocalShimmerProgress provides progress) {
            content()
        }
    }
}

@Composable
fun rememberCountUp(target: Int): State<Int> {
    val isReducedMotion = rememberIsReducedMotion()
    if (isReducedMotion) {
        return remember(target) { mutableIntStateOf(target) }
    }

    var hasAnimated by rememberSaveable { mutableStateOf(false) }
    val animatable = remember { Animatable(if (hasAnimated) target.toFloat() else 0f) }

    LaunchedEffect(target) {
        if (!hasAnimated) {
            delay(150) // Stagger count-up animation so it starts after content is shown and doesn't contend with first frame layout, shimmer, cross-fade, and bottom-bar slide
            animatable.animateTo(
                targetValue = target.toFloat(),
                animationSpec = tween(durationMillis = Motion.COUNT_UP_DURATION_MS, easing = Motion.Linear)
            )
            hasAnimated = true
        } else {
            animatable.snapTo(target.toFloat())
        }
    }

    return remember(target) {
        derivedStateOf { animatable.value.toInt() }
    }
}

@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small
) {
    val isReducedMotion = rememberIsReducedMotion()
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surface

    if (isReducedMotion) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(baseColor)
        )
    } else {
        val progress = LocalShimmerProgress.current
        var widthPx by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = modifier
                .clip(shape)
                .onSizeChanged { widthPx = it.width.toFloat() }
                .drawWithContent {
                    val actualWidth = if (widthPx > 0f) widthPx else size.width
                    val shimmerX = progress * (actualWidth * 2f) - actualWidth
                    val brush = Brush.linearGradient(
                        colors = listOf(
                            baseColor,
                            highlightColor,
                            baseColor
                        ),
                        start = Offset(shimmerX, 0f),
                        end = Offset(shimmerX + actualWidth * 0.5f, size.height)
                    )
                    drawRect(brush = brush)
                }
        )
    }
}
