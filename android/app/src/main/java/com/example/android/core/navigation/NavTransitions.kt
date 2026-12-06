package com.example.android.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry

object NavTransitions {
    private const val DURATION = 220
    private const val TAB_FADE_OUT_DURATION = 90
    private const val TAB_FADE_IN_DURATION = 180
    private const val TAB_FADE_IN_DELAY = 90

    private val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    private fun isTopLevel(route: String?): Boolean {
        return (route != null) && topLevelRoutes.contains(route)
    }

    private val tabEnterTransition: EnterTransition = fadeIn(
        animationSpec = tween(
            durationMillis = TAB_FADE_IN_DURATION,
            delayMillis = TAB_FADE_IN_DELAY,
            easing = FastOutSlowInEasing
        )
    ) + scaleIn(
        initialScale = 0.96f,
        animationSpec = tween(
            durationMillis = TAB_FADE_IN_DURATION,
            delayMillis = TAB_FADE_IN_DELAY,
            easing = FastOutSlowInEasing
        )
    )

    private val tabExitTransition: ExitTransition = fadeOut(
        animationSpec = tween(
            durationMillis = TAB_FADE_OUT_DURATION,
            easing = LinearEasing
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
                animationSpec = tween(DURATION, easing = EmphasizedEasing)
            ) + fadeIn(
                animationSpec = tween(DURATION, easing = FastOutSlowInEasing)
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
                animationSpec = tween(DURATION, easing = EmphasizedEasing)
            ) + fadeOut(
                animationSpec = tween(DURATION, easing = FastOutSlowInEasing)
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
                animationSpec = tween(DURATION, easing = EmphasizedEasing)
            ) + fadeIn(
                animationSpec = tween(DURATION, easing = FastOutSlowInEasing)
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
                animationSpec = tween(DURATION, easing = EmphasizedEasing)
            ) + fadeOut(
                animationSpec = tween(DURATION, easing = FastOutSlowInEasing)
            )
        }
    }
}
