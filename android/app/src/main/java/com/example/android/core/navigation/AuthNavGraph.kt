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
        if (!userId.isNullOrEmpty()) {
            runBlocking { userPrefs.setOnboardingDoneForUser(userId, true) }
        } else {
            runBlocking { userPrefs.setOnboardingDone(true) }
        }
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
            onNavigateToRegister = {
                navController.navigate(Routes.Register.route) {
                    popUpTo(Routes.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onLoginSuccess = navigateOnLoginSuccess,
            onRegisterSuccess = navigateToProfileSetup
        )
    }
    composable(Routes.Register.route) {
        RegisterScreen(
            onNavigateToLogin = {
                navController.navigate(Routes.Login.route) {
                    popUpTo(Routes.Register.route) { inclusive = true }
                    launchSingleTop = true
                }
            },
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
