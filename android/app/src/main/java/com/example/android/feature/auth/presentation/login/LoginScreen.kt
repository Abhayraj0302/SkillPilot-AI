package com.example.android.feature.auth.presentation.login

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.feature.auth.presentation.AuthScreenContent
import com.example.android.feature.auth.presentation.AuthTab
import com.example.android.feature.auth.presentation.register.RegisterUiState
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
    onNavigateToRegister: () -> Unit = {},
    onLoginSuccess: () -> Unit = {},
    onRegisterSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val onComingSoon: () -> Unit = {
        scope.launch {
            snackbarHostState.showSnackbar("Coming soon")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        AuthScreenContent(
            selectedTab = AuthTab.SIGN_IN,
            onTabSelected = { tab ->
                if (tab == AuthTab.SIGN_UP) {
                    onNavigateToRegister()
                }
            },
            loginUiState = uiState,
            onLoginEmailChanged = viewModel::onEmailChanged,
            onLoginPasswordChanged = viewModel::onPasswordChanged,
            onToggleLoginPasswordVisibility = viewModel::togglePasswordVisibility,
            onLoginClick = { viewModel.login(onLoginSuccess) },
            registerUiState = RegisterUiState(),
            onFullNameChanged = {},
            onRegisterEmailChanged = {},
            onRegisterPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onToggleRegisterPasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onRegisterClick = {},
            onComingSoon = onComingSoon,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    SkillPilotTheme {
        AuthScreenContent(
            selectedTab = AuthTab.SIGN_IN,
            onTabSelected = {},
            loginUiState = LoginUiState(
                email = "aarav.sharma@campus.edu",
                password = "password123"
            ),
            onLoginEmailChanged = {},
            onLoginPasswordChanged = {},
            onToggleLoginPasswordVisibility = {},
            onLoginClick = {},
            registerUiState = RegisterUiState(),
            onFullNameChanged = {},
            onRegisterEmailChanged = {},
            onRegisterPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onToggleRegisterPasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onRegisterClick = {},
            onComingSoon = {}
        )
    }
}
