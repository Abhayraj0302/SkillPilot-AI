package com.example.android.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.android.core.datastore.TokenManager
import com.example.android.core.datastore.UserPrefs

@Composable
fun AppNavGraph(
    tokenManager: TokenManager,
    userPrefs: UserPrefs,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val token by tokenManager.accessToken.collectAsState(initial = null)
    val onboardingDone by userPrefs.onboardingDone.collectAsState(initial = false)

    val startDestination = when {
        token.isNullOrEmpty() -> Routes.Login.route
        !onboardingDone -> Routes.Welcome.route
        else -> Routes.Dashboard.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.Splash.route) {
            Text("Splash")
        }
        authNavGraph(navController)
        onboardingNavGraph(navController)
        mainNavGraph(navController)
    }
}
