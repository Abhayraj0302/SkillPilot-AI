package com.example.android.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.android.feature.onboarding.presentation.collegeselect.CollegeSelectScreen
import com.example.android.feature.onboarding.presentation.consent.ConsentScreen
import com.example.android.feature.onboarding.presentation.interests.InterestsScreen
import com.example.android.feature.onboarding.presentation.welcome.WelcomeScreen

fun NavGraphBuilder.onboardingNavGraph(navController: NavHostController) {
    composable(Routes.Welcome.route) {
        WelcomeScreen(
            onGetStartedClick = {
                navController.navigate(Routes.Register.route)
            },
            onSignInClick = {
                navController.navigate(Routes.Login.route)
            }
        )
    }
    composable(Routes.Consent.route) {
        ConsentScreen()
    }
    composable(Routes.CollegeSelect.route) {
        CollegeSelectScreen()
    }
    composable(Routes.Interests.route) {
        InterestsScreen()
    }
}
