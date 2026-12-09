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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

object Motion {
    const val FADE_DURATION_MS = 220
    const val TAB_TRANSITION_DURATION_MS = 150
    const val COUNT_UP_DURATION_MS = 500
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

private val NoShimmerProgress: () -> Float = { 0f }
val LocalShimmerProgress = staticCompositionLocalOf { NoShimmerProgress }
private val LocalShimmerActive = staticCompositionLocalOf { false }

private class ShimmerController {
    var activePlaceholders by mutableIntStateOf(0)
        private set

    fun placeholderEntered() {
        activePlaceholders++
    }

    fun placeholderLeft() {
        activePlaceholders = (activePlaceholders - 1).coerceAtLeast(0)
    }
}

private val LocalShimmerController = staticCompositionLocalOf<ShimmerController?> { null }

@Composable
fun ProvideShimmerProgress(
    content: @Composable () -> Unit
) {
    val isReducedMotion = rememberIsReducedMotion()
    val controller = remember { ShimmerController() }
    val isShimmerActive = !isReducedMotion && controller.activePlaceholders > 0
    val progress = if (isShimmerActive) {
        val transition = rememberInfiniteTransition(label = "SharedShimmerTransition")
        val progressState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = Motion.SHIMMER_DURATION_MS, easing = Motion.Linear),
                repeatMode = RepeatMode.Restart
            ),
            label = "SharedShimmerProgress"
        )
        remember(progressState) { { progressState.value } }
    } else {
        NoShimmerProgress
    }

    CompositionLocalProvider(
        LocalShimmerProgress provides progress,
        LocalShimmerActive provides isShimmerActive,
        LocalShimmerController provides controller,
        content = content
    )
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
fun AnimatedNumberText(
    target: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily? = null,
    format: (Int) -> String = { it.toString() }
) {
    val value by rememberCountUp(target)
    Text(
        text = format(value),
        modifier = modifier,
        style = style,
        fontFamily = fontFamily,
        color = color
    )
}

@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small
) {
    val isReducedMotion = rememberIsReducedMotion()
    val controller = LocalShimmerController.current
    if (!isReducedMotion && controller != null) {
        DisposableEffect(controller) {
            controller.placeholderEntered()
            onDispose { controller.placeholderLeft() }
        }
    }

    val isShimmerActive = LocalShimmerActive.current
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surface

    if (isReducedMotion || !isShimmerActive) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(baseColor)
        )
    } else {
        val progress = LocalShimmerProgress.current

        Box(
            modifier = modifier
                .clip(shape)
                .drawWithCache {
                    onDrawBehind {
                        val actualWidth = size.width
                        val shimmerX = progress() * (actualWidth * 2f) - actualWidth
                        val brush = Brush.linearGradient(
                            colors = listOf(baseColor, highlightColor, baseColor),
                            start = Offset(shimmerX, 0f),
                            end = Offset(shimmerX + actualWidth * 0.5f, size.height)
                        )
                        drawRect(brush = brush)
                    }
                }
        )
    }
}
