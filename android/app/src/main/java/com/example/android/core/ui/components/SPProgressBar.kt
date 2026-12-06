package com.example.android.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.snap
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.skillPilotColors

@Composable
fun SPProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp
) {
    var hasAnimated by rememberSaveable { mutableStateOf(false) }
    var targetProgress by remember { mutableFloatStateOf(if (hasAnimated) progress.coerceIn(0f, 1f) else 0f) }

    LaunchedEffect(progress) {
        targetProgress = progress.coerceIn(0f, 1f)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (hasAnimated) snap() else tween(durationMillis = 700, easing = FastOutSlowInEasing),
        finishedListener = {
            hasAnimated = true
        },
        label = "ProgressBarAnimation"
    )

    val trackColor = MaterialTheme.skillPilotColors.progressTrack
    val fillColor = MaterialTheme.colorScheme.primaryContainer

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(animatedProgress.coerceIn(0f, 1f), 0f..1f)
            }
            .drawBehind {
                val cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = cornerRadius
                )
                val fillWidth = size.width * animatedProgress.coerceIn(0f, 1f)
                if (fillWidth > 0f) {
                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset.Zero,
                        size = Size(width = fillWidth, height = size.height),
                        cornerRadius = cornerRadius
                    )
                }
            }
    )
}

@Preview(name = "SPProgressBar Light", showBackground = true)
@Composable
fun SPProgressBarLightPreview() {
    SkillPilotTheme {
        SPProgressBar(progress = 0.65f)
    }
}

@Preview(name = "SPProgressBar Dark", showBackground = true)
@Composable
fun SPProgressBarDarkPreview() {
    SkillPilotTheme {
        SPProgressBar(progress = 0.65f)
    }
}
