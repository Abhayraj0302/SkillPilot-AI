package com.example.android.core.navigation

import androidx.navigation.NavHostController

val topLevelRoutes = bottomNavItems.map { it.route }.toSet()

fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(Routes.Dashboard.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavHostController.navigateTo(route: String) {
    if (topLevelRoutes.contains(route)) {
        navigateToTopLevel(route)
    } else {
        navigate(route) {
            launchSingleTop = true
        }
    }
}
