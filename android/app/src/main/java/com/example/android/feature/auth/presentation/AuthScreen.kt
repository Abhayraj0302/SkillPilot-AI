package com.example.android.feature.auth.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPTextField
import com.example.android.core.ui.components.StatefulButton
import com.example.android.core.ui.components.StatefulButtonState
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.feature.auth.presentation.login.LoginUiState
import com.example.android.feature.auth.presentation.login.LoginViewModel
import com.example.android.feature.auth.presentation.register.RegisterUiState
import com.example.android.feature.auth.presentation.register.RegisterViewModel
import kotlinx.coroutines.launch

enum class AuthTab {
    SIGN_IN,
    SIGN_UP
}

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    initialTab: AuthTab = AuthTab.SIGN_IN,
    loginViewModel: LoginViewModel = hiltViewModel(),
    registerViewModel: RegisterViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit = {},
    onRegisterSuccess: () -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }

    val loginUiState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val registerUiState by registerViewModel.uiState.collectAsStateWithLifecycle()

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
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            loginUiState = loginUiState,
            onLoginEmailChanged = loginViewModel::onEmailChanged,
            onLoginPasswordChanged = loginViewModel::onPasswordChanged,
            onToggleLoginPasswordVisibility = loginViewModel::togglePasswordVisibility,
            onLoginClick = { loginViewModel.login(onLoginSuccess) },
            registerUiState = registerUiState,
            onFullNameChanged = registerViewModel::onFullNameChanged,
            onRegisterEmailChanged = registerViewModel::onEmailChanged,
            onRegisterPasswordChanged = registerViewModel::onPasswordChanged,
            onConfirmPasswordChanged = registerViewModel::onConfirmPasswordChanged,
            onToggleRegisterPasswordVisibility = registerViewModel::togglePasswordVisibility,
            onToggleConfirmPasswordVisibility = registerViewModel::toggleConfirmPasswordVisibility,
            onRegisterClick = { registerViewModel.register(onRegisterSuccess) },
            onComingSoon = onComingSoon,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun AuthScreenContent(
    selectedTab: AuthTab,
    onTabSelected: (AuthTab) -> Unit,
    loginUiState: LoginUiState,
    onLoginEmailChanged: (String) -> Unit,
    onLoginPasswordChanged: (String) -> Unit,
    onToggleLoginPasswordVisibility: () -> Unit,
    onLoginClick: () -> Unit,
    registerUiState: RegisterUiState,
    onFullNameChanged: (String) -> Unit,
    onRegisterEmailChanged: (String) -> Unit,
    onRegisterPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onToggleRegisterPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier,
    onComingSoon: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(12.dp))

            // Header Title & Subtitle (dynamically updates based on selectedTab)
            AnimatedContent(
                targetState = selectedTab,
                label = "HeaderTransition",
                transitionSpec = { fadeIn() togetherWith fadeOut() }
            ) { tab ->
                Column {
                    Text(
                        text = if (tab == AuthTab.SIGN_IN) "Welcome back" else "Create an account",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (tab == AuthTab.SIGN_IN) "Your progress, right where you left it." else "Start building evidence for your career.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tab Selector Row (Sign in / Sign up)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sign in tab
                val isSignInSelected = selectedTab == AuthTab.SIGN_IN
                Surface(
                    onClick = { onTabSelected(AuthTab.SIGN_IN) },
                    shape = CircleShape,
                    color = if (isSignInSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Sign in",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSignInSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSignInSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }

                // Sign up tab
                val isSignUpSelected = selectedTab == AuthTab.SIGN_UP
                Surface(
                    onClick = { onTabSelected(AuthTab.SIGN_UP) },
                    shape = CircleShape,
                    color = if (isSignUpSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Sign up",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSignUpSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSignUpSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Dynamic Form Content (Sign in fields vs Sign up fields)
            AnimatedContent(
                targetState = selectedTab,
                label = "FormContentTransition",
                transitionSpec = { fadeIn() togetherWith fadeOut() }
            ) { tab ->
                if (tab == AuthTab.SIGN_IN) {
                    SignInFormContent(
                        uiState = loginUiState,
                        onEmailChanged = onLoginEmailChanged,
                        onPasswordChanged = onLoginPasswordChanged,
                        onTogglePasswordVisibility = onToggleLoginPasswordVisibility,
                        onLoginClick = onLoginClick,
                        onComingSoon = onComingSoon
                    )
                } else {
                    SignUpFormContent(
                        uiState = registerUiState,
                        onFullNameChanged = onFullNameChanged,
                        onEmailChanged = onRegisterEmailChanged,
                        onPasswordChanged = onRegisterPasswordChanged,
                        onConfirmPasswordChanged = onConfirmPasswordChanged,
                        onTogglePasswordVisibility = onToggleRegisterPasswordVisibility,
                        onToggleConfirmPasswordVisibility = onToggleConfirmPasswordVisibility,
                        onRegisterClick = onRegisterClick,
                        onComingSoon = onComingSoon
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Terms & Privacy Footer
        Text(
            text = "By continuing, you agree to our Terms and Privacy Policy.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SignInFormContent(
    uiState: LoginUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLoginClick: () -> Unit,
    onComingSoon: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Email Input Field
        SPTextField(
            value = uiState.email,
            onValueChange = onEmailChanged,
            label = "College or personal email",
            placeholder = "abhay.raj@campus.edu",
            isError = uiState.emailError != null,
            errorMessage = uiState.emailError,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Rounded.MailOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Password Input Field
        SPTextField(
            value = uiState.password,
            onValueChange = onPasswordChanged,
            label = "Password",
            placeholder = "********",
            isError = uiState.passwordError != null,
            errorMessage = uiState.passwordError,
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Icon(
                        imageVector = if (uiState.isPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = "Toggle Password Visibility",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Forgot Password Link
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Forgot password?",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onComingSoon() }
            )
        }

        if (!uiState.errorMessage.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = uiState.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Primary Sign in Button
        val loginButtonState = when {
            uiState.isLoading -> StatefulButtonState.LOADING
            uiState.isSuccess -> StatefulButtonState.SUCCESS
            uiState.errorMessage != null && !uiState.isLoading -> StatefulButtonState.ERROR
            else -> StatefulButtonState.IDLE
        }

        StatefulButton(
            text = "Sign in",
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth(),
            loadingText = "Signing in...",
            successText = "Signed in",
            errorText = "Retry",
            state = loginButtonState,
            onErrorClick = onLoginClick,
            enabled = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        // "or" Text Divider
        Text(
            text = "or",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Outlined "Continue with Google" Button
        SPButton(
            text = "Continue with Google",
            onClick = onComingSoon,
            isOutlined = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SignUpFormContent(
    uiState: RegisterUiState,
    onFullNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onRegisterClick: () -> Unit,
    onComingSoon: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Full Name Input Field
        SPTextField(
            value = uiState.fullName,
            onValueChange = onFullNameChanged,
            label = "Full name",
            placeholder = "Aarav Sharma",
            isError = uiState.fullNameError != null,
            errorMessage = uiState.fullNameError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email Input Field
        SPTextField(
            value = uiState.email,
            onValueChange = onEmailChanged,
            label = "College or personal email",
            placeholder = "Abhayraj.sharma@campus.edu",
            isError = uiState.emailError != null,
            errorMessage = uiState.emailError,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Rounded.MailOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Password Input Field
        SPTextField(
            value = uiState.password,
            onValueChange = onPasswordChanged,
            label = "Password",
            placeholder = "********",
            isError = uiState.passwordError != null,
            errorMessage = uiState.passwordError,
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Icon(
                        imageVector = if (uiState.isPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = "Toggle Password Visibility",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Confirm Password Input Field
        SPTextField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChanged,
            placeholder = "********",
            label = "Confirm password",
            isError = uiState.confirmPasswordError != null,
            errorMessage = uiState.confirmPasswordError,
            trailingIcon = {
                IconButton(onClick = onToggleConfirmPasswordVisibility) {
                    Icon(
                        imageVector = if (uiState.isConfirmPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = "Toggle Confirm Password Visibility",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            visualTransformation = if (uiState.isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (!uiState.errorMessage.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = uiState.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Primary Sign up Button
        val registerButtonState = when {
            uiState.isLoading -> StatefulButtonState.LOADING
            uiState.isSuccess -> StatefulButtonState.SUCCESS
            uiState.errorMessage != null && !uiState.isLoading -> StatefulButtonState.ERROR
            else -> StatefulButtonState.IDLE
        }

        StatefulButton(
            text = "Sign up",
            onClick = onRegisterClick,
            modifier = Modifier.fillMaxWidth(),
            loadingText = "Creating account...",
            successText = "Account Created",
            errorText = "Retry",
            state = registerButtonState,
            onErrorClick = onRegisterClick,
            enabled = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // "or" Text Divider
        Text(
            text = "or",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Outlined "Continue with Google" Button
        SPButton(
            text = "Continue with Google",
            onClick = onComingSoon,
            isOutlined = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AuthScreenSignInPreview() {
    SkillPilotTheme {
        AuthScreenContent(
            selectedTab = AuthTab.SIGN_IN,
            onTabSelected = {},
            loginUiState = LoginUiState(email = "abhay.raj@campus.edu"),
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AuthScreenSignUpPreview() {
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
