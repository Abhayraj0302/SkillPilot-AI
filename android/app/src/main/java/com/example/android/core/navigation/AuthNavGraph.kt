package com.example.android.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.android.feature.auth.presentation.login.LoginScreen
import com.example.android.feature.auth.presentation.register.RegisterScreen

fun NavGraphBuilder.authNavGraph(navController: NavHostController) {
    composable(Routes.Login.route) {
        LoginScreen()
    }
    composable(Routes.Register.route) {
        RegisterScreen()
    }
}
