package com.example.android.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.android.core.datastore.TokenManager
import com.example.android.core.datastore.UserPrefs
import com.example.android.core.ui.components.SkillPilotBottomNavigation
import kotlinx.coroutines.flow.first

@Composable
fun AppNavGraph(
    tokenManager: TokenManager,
    userPrefs: UserPrefs,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val startDestination by produceState<String?>(initialValue = null, tokenManager, userPrefs) {
        val token = tokenManager.accessToken.first()
        val onboardingDone = userPrefs.onboardingDone.first()
        value = when {
            token.isNullOrEmpty() -> Routes.Login.route
            !onboardingDone -> Routes.Welcome.route
            else -> Routes.Dashboard.route
        }
    }

    val currentStartDestination = startDestination
    if (currentStartDestination == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val isTopLevel = currentRoute in topLevelRoutes

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = isTopLevel,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                SkillPilotBottomNavigation(
                    currentRoute = currentRoute ?: Routes.Dashboard.route,
                    onItemSelected = { item -> navController.navigateToTopLevel(item.route) }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = currentStartDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
            enterTransition = NavTransitions.enterTransition,
            exitTransition = NavTransitions.exitTransition,
            popEnterTransition = NavTransitions.popEnterTransition,
            popExitTransition = NavTransitions.popExitTransition
        ) {
            composable(Routes.Splash.route) {
                Text("Splash")
            }
            authNavGraph(navController)
            onboardingNavGraph(navController)
            mainNavGraph(navController)
        }
    }
}
