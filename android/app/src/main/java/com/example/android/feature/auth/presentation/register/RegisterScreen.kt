package com.example.android.feature.auth.presentation.register

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.android.feature.auth.presentation.login.LoginUiState
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
    onNavigateToLogin: () -> Unit = {},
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

    LaunchedEffect(Unit) {
        viewModel.resetState()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        AuthScreenContent(
            selectedTab = AuthTab.SIGN_UP,
            onTabSelected = { tab ->
                if (tab == AuthTab.SIGN_IN) {
                    onNavigateToLogin()
                }
            },
            loginUiState = LoginUiState(),
            onLoginEmailChanged = {},
            onLoginPasswordChanged = {},
            onToggleLoginPasswordVisibility = {},
            onLoginClick = {},
            registerUiState = uiState,
            onFullNameChanged = viewModel::onFullNameChanged,
            onRegisterEmailChanged = viewModel::onEmailChanged,
            onRegisterPasswordChanged = viewModel::onPasswordChanged,
            onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
            onToggleRegisterPasswordVisibility = viewModel::togglePasswordVisibility,
            onToggleConfirmPasswordVisibility = viewModel::toggleConfirmPasswordVisibility,
            onRegisterClick = { viewModel.register(onRegisterSuccess) },
            onComingSoon = onComingSoon,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    SkillPilotTheme {
        AuthScreenContent(
            selectedTab = AuthTab.SIGN_UP,
            onTabSelected = {},
            loginUiState = LoginUiState(),
            onLoginEmailChanged = {},
            onLoginPasswordChanged = {},
            onToggleLoginPasswordVisibility = {},
            onLoginClick = {},
            registerUiState = RegisterUiState(
                fullName = "Abhay Raj",
                email = "Abhay.raj@campus.edu"
            ),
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
