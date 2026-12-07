package com.example.android.core.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.android.core.datastore.TokenManager
import com.example.android.core.datastore.UserPrefs
import com.example.android.feature.auth.presentation.login.LoginScreen
import com.example.android.feature.auth.presentation.register.RegisterScreen
import com.example.android.feature.onboarding.presentation.profilesetup.ProfileSetupScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    tokenManager: TokenManager,
    userPrefs: UserPrefs
) {
    val navigateOnLoginSuccess = {
        val userId = runBlocking { tokenManager.userId.first() }
        val onboardingDone = if (!userId.isNullOrEmpty()) {
            runBlocking { userPrefs.onboardingDoneForUser(userId).first() }
        } else {
            runBlocking { userPrefs.onboardingDone.first() }
        }
        val targetRoute = if (onboardingDone) Routes.Dashboard.route else Routes.ProfileSetup.route
        navController.navigate(targetRoute) {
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
            onLoginSuccess = navigateOnLoginSuccess,
            onRegisterSuccess = navigateToProfileSetup
        )
    }
    composable(Routes.Register.route) {
        RegisterScreen(
            onLoginSuccess = navigateOnLoginSuccess,
            onRegisterSuccess = navigateToProfileSetup
        )
    }
    composable(Routes.ProfileSetup.route) {
        ProfileSetupScreen(
            onContinueClick = {
                val userId = runBlocking { tokenManager.userId.first() }
                if (!userId.isNullOrEmpty()) {
                    runBlocking { userPrefs.setOnboardingDoneForUser(userId, true) }
                } else {
                    runBlocking { userPrefs.setOnboardingDone(true) }
                }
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
