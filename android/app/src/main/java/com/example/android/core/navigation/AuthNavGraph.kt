package com.example.android.core.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.android.feature.auth.presentation.login.LoginScreen
import com.example.android.feature.auth.presentation.register.RegisterScreen
import com.example.android.feature.onboarding.presentation.profilesetup.ProfileSetupScreen

fun NavGraphBuilder.authNavGraph(navController: NavHostController) {
    val navigateToDashboard = {
        navController.navigate(Routes.Dashboard.route) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateToProfileSetup = {
        navController.navigate(Routes.ProfileSetup.route) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
        }
    }

    composable(Routes.Login.route) {
        LoginScreen(
            onLoginSuccess = navigateToDashboard,
            onRegisterSuccess = navigateToProfileSetup
        )
    }
    composable(Routes.Register.route) {
        RegisterScreen(
            onLoginSuccess = navigateToDashboard,
            onRegisterSuccess = navigateToProfileSetup
        )
    }
    composable(Routes.ProfileSetup.route) {
        ProfileSetupScreen(
            onContinueClick = {
                navController.navigate(Routes.Dashboard.route) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onBackClick = {
                if (navController.previousBackStackEntry != null) {
                    navController.popBackStack()
                }
            }
        )
    }
}
