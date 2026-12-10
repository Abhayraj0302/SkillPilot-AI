package com.example.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.android.core.datastore.TokenManager
import com.example.android.core.datastore.UserPrefs
import com.example.android.core.navigation.AppNavGraph
import com.example.android.core.network.SessionManager
import com.example.android.core.ui.theme.SkillPilotTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var startDestinationReady = false

    @Inject
    lateinit var tokenManager: TokenManager

    @Inject
    lateinit var userPrefs: UserPrefs

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { !startDestinationReady }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkillPilotTheme {
                AppNavGraph(
                    tokenManager = tokenManager,
                    userPrefs = userPrefs,
                    sessionManager = sessionManager,
                    onStartDestinationReady = { startDestinationReady = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
