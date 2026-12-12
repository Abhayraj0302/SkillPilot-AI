package com.example.android.core.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.android.core.ui.theme.SkillPilotTheme

enum class StatefulButtonState {
    IDLE,
    LOADING,
    SUCCESS,
    ERROR
}

@Composable
fun StatefulButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loadingText: String = "Loading...",
    successText: String = "Success",
    errorText: String = "Retry",
    state: StatefulButtonState = StatefulButtonState.IDLE,
    onErrorClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val isLoading = state == StatefulButtonState.LOADING
    val isSuccess = state == StatefulButtonState.SUCCESS
    val isError = state == StatefulButtonState.ERROR
    val effectiveEnabled = enabled && !isLoading && !isSuccess

    LaunchedEffect(interactionSource, effectiveEnabled, haptic) {
        if (effectiveEnabled || isError) {
            interactionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Press) {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                }
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed && (effectiveEnabled || isError)) 0.97f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "StatefulButtonPressScale"
    )

    val activeContainerColor = when (state) {
        StatefulButtonState.SUCCESS -> Color(0xFF15803D) // Success green
        StatefulButtonState.ERROR -> MaterialTheme.colorScheme.error
        else -> containerColor ?: MaterialTheme.colorScheme.primary
    }

    val activeContentColor = when (state) {
        StatefulButtonState.SUCCESS -> Color.White
        StatefulButtonState.ERROR -> MaterialTheme.colorScheme.onError
        else -> contentColor ?: MaterialTheme.colorScheme.onPrimary
    }

    Button(
        onClick = {
            when (state) {
                StatefulButtonState.ERROR -> {
                    if (onErrorClick != null) onErrorClick() else onClick()
                }
                StatefulButtonState.IDLE -> onClick()
                else -> {}
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        enabled = effectiveEnabled || isError,
        shape = CircleShape,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = activeContainerColor,
            contentColor = activeContentColor,
            disabledContainerColor = activeContainerColor.copy(alpha = 0.6f),
            disabledContentColor = activeContentColor.copy(alpha = 0.6f)
        )
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220)))
                    .togetherWith(fadeOut(animationSpec = tween(180)) + scaleOut(targetScale = 0.92f, animationSpec = tween(180)))
            },
            label = "StatefulButtonContentAnimation"
        ) { currentState ->
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (currentState) {
                    StatefulButtonState.IDLE -> {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    StatefulButtonState.LOADING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = activeContentColor,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = loadingText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    StatefulButtonState.SUCCESS -> {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = successText,
                            modifier = Modifier.size(22.dp),
                            tint = activeContentColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = successText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    StatefulButtonState.ERROR -> {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = errorText,
                            modifier = Modifier.size(22.dp),
                            tint = activeContentColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "StatefulButton IDLE", showBackground = true)
@Composable
fun StatefulButtonIdlePreview() {
    SkillPilotTheme {
        StatefulButton(
            text = "Upload Document",
            state = StatefulButtonState.IDLE,
            onClick = {}
        )
    }
}

@Preview(name = "StatefulButton LOADING", showBackground = true)
@Composable
fun StatefulButtonLoadingPreview() {
    SkillPilotTheme {
        StatefulButton(
            text = "Upload Document",
            loadingText = "Uploading...",
            state = StatefulButtonState.LOADING,
            onClick = {}
        )
    }
}

@Preview(name = "StatefulButton SUCCESS", showBackground = true)
@Composable
fun StatefulButtonSuccessPreview() {
    SkillPilotTheme {
        StatefulButton(
            text = "Upload Document",
            successText = "Uploaded Successfully",
            state = StatefulButtonState.SUCCESS,
            onClick = {}
        )
    }
}

@Preview(name = "StatefulButton ERROR", showBackground = true)
@Composable
fun StatefulButtonErrorPreview() {
    SkillPilotTheme {
        StatefulButton(
            text = "Upload Document",
            errorText = "Upload Failed - Retry",
            state = StatefulButtonState.ERROR,
            onClick = {}
        )
    }
}
