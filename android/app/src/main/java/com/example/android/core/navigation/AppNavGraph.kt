package com.example.android.core.navigation

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.android.core.datastore.TokenManager
import com.example.android.core.datastore.UserPrefs
import com.example.android.core.network.SessionEvent
import com.example.android.core.network.SessionManager
import com.example.android.core.ui.components.SkillPilotBottomNavigation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

@Composable
fun AppNavGraph(
    tokenManager: TokenManager,
    userPrefs: UserPrefs,
    sessionManager: SessionManager,
    modifier: Modifier = Modifier,
    onStartDestinationReady: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    val startDestination by produceState<String?>(
        initialValue = null,
        tokenManager,
        userPrefs,
        onStartDestinationReady
    ) {
        try {
            tokenManager.hydrate()
            val token = tokenManager.cachedAccessToken ?: tokenManager.accessToken.first()
            val userId = tokenManager.userId.first()
            val onboardingDone = if (!userId.isNullOrEmpty()) {
                userPrefs.onboardingDoneForUser(userId).first()
            } else {
                userPrefs.onboardingDone.first()
            }
            value = when {
                token.isNullOrEmpty() -> Routes.Welcome.route
                !onboardingDone -> Routes.ProfileSetup.route
                else -> Routes.Dashboard.route
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.e("AppNavGraph", "Could not resolve app start destination", error)
            value = Routes.Welcome.route
        }
        onStartDestinationReady()
    }

    LaunchedEffect(Unit) {
        sessionManager.sessionEvents.collect { event ->
            if (event is SessionEvent.SessionExpired) {
                navController.navigate(Routes.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val currentStartDestination = startDestination
    if (currentStartDestination == null) {
        return
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val isTopLevel = currentRoute in topLevelRoutes
    val authScope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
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
                authNavGraph(navController, tokenManager, userPrefs, authScope)
                onboardingNavGraph(navController)
                mainNavGraph(navController)
            }

            AnimatedVisibility(
                visible = isTopLevel,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                SkillPilotBottomNavigation(
                    currentRoute = currentRoute ?: Routes.Dashboard.route,
                    onItemSelected = { item -> navController.navigateToTopLevel(item.route) }
                )
            }
        }
    }
}
