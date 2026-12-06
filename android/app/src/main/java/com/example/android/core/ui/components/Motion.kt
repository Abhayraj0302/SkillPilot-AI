package com.example.android.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Shape

@Composable
fun rememberCountUp(target: Int): State<Int> {
    var hasAnimated by rememberSaveable { mutableStateOf(false) }
    val animatable = remember { Animatable(if (hasAnimated) target.toFloat() else 0f) }

    LaunchedEffect(target) {
        if (!hasAnimated) {
            animatable.animateTo(
                targetValue = target.toFloat(),
                animationSpec = tween(durationMillis = 800, easing = LinearEasing)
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
    val transition = rememberInfiniteTransition(label = "SkeletonShimmerTransition")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SkeletonShimmerValue"
    )

    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithContent {
                val shimmerProgress = translateAnim.value
                val brush = Brush.linearGradient(
                    colors = listOf(
                        baseColor,
                        highlightColor,
                        baseColor
                    ),
                    start = Offset(shimmerProgress - 200f, shimmerProgress - 200f),
                    end = Offset(shimmerProgress, shimmerProgress)
                )
                drawRect(brush = brush)
            }
    )
}
