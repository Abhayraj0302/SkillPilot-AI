package com.example.android.core.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Motion tokens for the Notification Badge transition from transitions.dev
 * Docs: https://transitions.dev/detail.html?t=notification-badge
 */
object NotificationBadgeTokens {
    const val SLIDE_DURATION_MS = 260
    const val POP_DURATION_MS = 500
    const val POP_CLOSE_DURATION_MS = 180
    const val FADE_DURATION_MS = 400
    const val FADE_CLOSE_DURATION_MS = 180

    val BlurRadius: Dp = 2.dp
    val OffsetX: Dp = (-8.2).dp
    val OffsetY: Dp = 12.4.dp

    val SlideEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val PopEase = CubicBezierEasing(0.34f, 1.36f, 0.64f, 1.0f)
    val CloseEase = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)
}

/**
 * Custom Notification Badge transition based on transitions.dev.
 *
 * Implements the two-tier motion system:
 * - Outer wrapper (.t-badge): slide-in animation from (-8.2dp, 12.4dp) to (0dp, 0dp).
 * - Inner dot (.t-badge-dot): spring pop scale (0 -> 1), fade (0 -> 1), and blur (2dp -> 0dp) on enter;
 *   fast shrink scale (1 -> 0), fade out, and blur (0dp -> 2dp) on exit.
 */
@Composable
fun NotificationBadge(
    visible: Boolean,
    modifier: Modifier = Modifier,
    badgeContent: @Composable () -> Unit
) {
    val isReducedMotion = rememberIsReducedMotion()
    val density = LocalDensity.current

    val offsetXPx = remember(density) { with(density) { NotificationBadgeTokens.OffsetX.toPx() } }
    val offsetYPx = remember(density) { with(density) { NotificationBadgeTokens.OffsetY.toPx() } }

    if (isReducedMotion) {
        if (visible) {
            Box(modifier = modifier) {
                badgeContent()
            }
        }
        return
    }

    val transition = updateTransition(targetState = visible, label = "t-badge-transition")

    // 1. Wrapper Slide Animation (.t-badge)
    val slideProgress by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(
                    durationMillis = NotificationBadgeTokens.SLIDE_DURATION_MS,
                    easing = NotificationBadgeTokens.SlideEase
                )
            } else {
                snap()
            }
        },
        label = "t-badge-slide"
    ) { isOpen ->
        if (isOpen) 1f else 0f
    }

    // 2. Inner Dot Scale Animation (.t-badge-dot)
    val scale by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(
                    durationMillis = NotificationBadgeTokens.POP_DURATION_MS,
                    easing = NotificationBadgeTokens.PopEase
                )
            } else {
                tween(
                    durationMillis = NotificationBadgeTokens.POP_CLOSE_DURATION_MS,
                    easing = NotificationBadgeTokens.CloseEase
                )
            }
        },
        label = "t-badge-dot-scale"
    ) { isOpen ->
        if (isOpen) 1f else 0f
    }

    // 3. Inner Dot Alpha / Fade Animation (.t-badge-dot)
    val alpha by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(
                    durationMillis = NotificationBadgeTokens.FADE_DURATION_MS,
                    easing = NotificationBadgeTokens.PopEase
                )
            } else {
                tween(
                    durationMillis = NotificationBadgeTokens.FADE_CLOSE_DURATION_MS,
                    easing = NotificationBadgeTokens.CloseEase
                )
            }
        },
        label = "t-badge-dot-fade"
    ) { isOpen ->
        if (isOpen) 1f else 0f
    }

    // 4. Inner Dot Blur Animation (.t-badge-dot)
    val blurRadius by transition.animateDp(
        transitionSpec = {
            if (targetState) {
                tween(
                    durationMillis = NotificationBadgeTokens.POP_DURATION_MS,
                    easing = NotificationBadgeTokens.PopEase
                )
            } else {
                tween(
                    durationMillis = NotificationBadgeTokens.POP_CLOSE_DURATION_MS,
                    easing = NotificationBadgeTokens.CloseEase
                )
            }
        },
        label = "t-badge-dot-blur"
    ) { isOpen ->
        if (isOpen) 0.dp else NotificationBadgeTokens.BlurRadius
    }

    // Don't render if fully closed and finished animating
    if (!visible && (scale == 0f) && (alpha == 0f)) {
        return
    }

    val currentSlideX = (1f - slideProgress) * offsetXPx
    val currentSlideY = (1f - slideProgress) * offsetYPx

    Box(
        modifier = modifier.offset {
            IntOffset(currentSlideX.roundToInt(), currentSlideY.roundToInt())
        }
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                    transformOrigin = TransformOrigin.Center
                }
                .then(
                    if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier
                )
        ) {
            badgeContent()
        }
    }
}

/**
 * Standard badge dot UI component rendering unread notification count or red indicator.
 */
@Composable
fun NotificationBadgeDot(
    modifier: Modifier = Modifier,
    count: Int? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.error,
    contentColor: Color = MaterialTheme.colorScheme.onError
) {
    Surface(
        shape = CircleShape,
        color = backgroundColor,
        contentColor = contentColor,
        modifier = modifier
    ) {
        if (count != null && count > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (count > 99) "99+" else count.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 10.sp
                    ),
                    color = contentColor
                )
            }
        } else {
            Box(
                modifier = Modifier.size(10.dp)
            )
        }
    }
}

/**
 * Container box anchoring [NotificationBadge] relative to a trigger composable (e.g., bell icon).
 */
@Composable
fun NotificationBadgeBox(
    visible: Boolean,
    modifier: Modifier = Modifier,
    badgeCount: Int? = null,
    badgeAlignment: Alignment = Alignment.TopEnd,
    badgeOffset: Dp = (-2).dp,
    badge: @Composable () -> Unit = { NotificationBadgeDot(count = badgeCount) },
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        content()
        NotificationBadge(
            visible = visible,
            modifier = Modifier
                .align(badgeAlignment)
                .offset(x = -badgeOffset, y = badgeOffset)
        ) {
            badge()
        }
    }
}
