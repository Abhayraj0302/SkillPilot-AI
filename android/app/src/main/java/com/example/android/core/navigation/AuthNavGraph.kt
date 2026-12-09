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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    tokenManager: TokenManager,
    userPrefs: UserPrefs,
    scope: CoroutineScope
) {
    suspend fun markOnboardingDone() {
        val userId = tokenManager.userId.first()
        if (!userId.isNullOrEmpty()) {
            userPrefs.setOnboardingDoneForUser(userId, true)
        } else {
            userPrefs.setOnboardingDone(true)
        }
    }

    val navigateToDashboard = {
        navController.navigate(Routes.Dashboard.route) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateOnLoginSuccess: () -> Unit = {
        scope.launch {
            markOnboardingDone()
            navigateToDashboard()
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
                scope.launch {
                    markOnboardingDone()
                    navigateToDashboard()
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
