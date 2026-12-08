package com.example.android.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry
import com.example.android.core.ui.components.Motion

object NavTransitions {
    private fun isTopLevel(route: String?): Boolean {
        return (route != null) && topLevelRoutes.contains(route)
    }

    private val tabEnterTransition: EnterTransition = fadeIn(
        animationSpec = tween(
            durationMillis = Motion.TAB_FADE_IN_DURATION_MS,
            delayMillis = Motion.TAB_FADE_IN_DELAY_MS,
            easing = Motion.FastOutSlowIn
        )
    ) + scaleIn(
        initialScale = 0.96f,
        animationSpec = tween(
            durationMillis = Motion.TAB_FADE_IN_DURATION_MS,
            delayMillis = Motion.TAB_FADE_IN_DELAY_MS,
            easing = Motion.FastOutSlowIn
        )
    )

    private val tabExitTransition: ExitTransition = fadeOut(
        animationSpec = tween(
            durationMillis = Motion.TAB_FADE_OUT_DURATION_MS,
            easing = Motion.Linear
        )
    )

    val enterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        val initialRoute = initialState.destination.route
        val targetRoute = targetState.destination.route

        if (isTopLevel(initialRoute) && isTopLevel(targetRoute)) {
            tabEnterTransition
        } else {
            slideInHorizontally(
                initialOffsetX = { width -> (width * 0.12f).toInt() },
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.EmphasizedEasing)
            ) + fadeIn(
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.FastOutSlowIn)
            )
        }
    }

    val exitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        val initialRoute = initialState.destination.route
        val targetRoute = targetState.destination.route

        if (isTopLevel(initialRoute) && isTopLevel(targetRoute)) {
            tabExitTransition
        } else {
            slideOutHorizontally(
                targetOffsetX = { width -> (-width * 0.12f).toInt() },
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.EmphasizedEasing)
            ) + fadeOut(
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.FastOutSlowIn)
            )
        }
    }

    val popEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        val initialRoute = initialState.destination.route
        val targetRoute = targetState.destination.route

        if (isTopLevel(initialRoute) && isTopLevel(targetRoute)) {
            tabEnterTransition
        } else {
            slideInHorizontally(
                initialOffsetX = { width -> (-width * 0.12f).toInt() },
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.EmphasizedEasing)
            ) + fadeIn(
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.FastOutSlowIn)
            )
        }
    }

    val popExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        val initialRoute = initialState.destination.route
        val targetRoute = targetState.destination.route

        if (isTopLevel(initialRoute) && isTopLevel(targetRoute)) {
            tabExitTransition
        } else {
            slideOutHorizontally(
                targetOffsetX = { width -> (width * 0.12f).toInt() },
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.EmphasizedEasing)
            ) + fadeOut(
                animationSpec = tween(Motion.FADE_DURATION_MS, easing = Motion.FastOutSlowIn)
            )
        }
    }
}
