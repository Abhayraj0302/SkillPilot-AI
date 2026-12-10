package com.example.android.feature.profile.presentation.editprofile

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.FormSkeleton
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPTextField
import com.example.android.core.ui.components.StatefulButton
import com.example.android.core.ui.components.StatefulButtonState
import com.example.android.core.ui.theme.ResumePageBadgeBg
import com.example.android.core.ui.theme.ResumeTextBody
import com.example.android.core.ui.theme.ResumeTextHeader
import com.example.android.core.ui.theme.ResumeTextMuted
import com.example.android.core.ui.theme.ResumeTextSub
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.feature.profile.presentation.components.ProfileSyncStatusBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    EditProfileScreenContent(
        uiState = uiState,
        onFullNameChanged = viewModel::onFullNameChanged,
        onBioChanged = viewModel::onBioChanged,
        onPhoneChanged = viewModel::onPhoneChanged,
        onLinkedinUrlChanged = viewModel::onLinkedinUrlChanged,
        onGithubUrlChanged = viewModel::onGithubUrlChanged,
        onPortfolioUrlChanged = viewModel::onPortfolioUrlChanged,
        onSkillsChanged = viewModel::onSkillsChanged,
        onTargetRoleSelected = viewModel::onTargetRoleSelected,
        onCustomTargetRoleChanged = viewModel::onCustomTargetRoleChanged,
        onSaveClick = { viewModel.saveProfile(onNavigateBack) },
        onCancelClick = onNavigateBack,
        onRetryClick = viewModel::retryRefresh,
        onRetrySync = viewModel::retryFailedSync,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreenContent(
    uiState: EditProfileUiState,
    onFullNameChanged: (String) -> Unit,
    onBioChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onLinkedinUrlChanged: (String) -> Unit,
    onGithubUrlChanged: (String) -> Unit,
    onPortfolioUrlChanged: (String) -> Unit,
    onSkillsChanged: (String) -> Unit,
    onTargetRoleSelected: (String) -> Unit,
    onCustomTargetRoleChanged: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = {},
    onRetrySync: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCancelClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }

                    Text(
                        text = stringResource(R.string.edit_profile_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() }
                    )

                    Spacer(modifier = Modifier.size(48.dp))
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.xl)
        ) {
            if (uiState.errorMessage != null) {
                ErrorView(message = uiState.errorMessage ?: "", onRetry = onRetryClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
            uiState.refreshErrorMessage?.let { message ->
                ErrorView(message = message, onRetry = onRetryClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
            ProfileSyncStatusBanner(
                isRefreshing = uiState.isRefreshing,
                isStale = uiState.isStale,
                isPendingSync = uiState.isPendingSync,
                isSyncFailed = uiState.isSyncFailed,
                onRetrySync = onRetrySync
            )

            AnimatedContent(
                targetState = uiState.isLoading,
                transitionSpec = {
                    fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                    fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                },
                label = "EditProfileLoadingTransition"
            ) { isLoading ->
                if (isLoading) {
                    FormSkeleton(fieldCount = 8, multilineFieldIndex = 2)
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Full Name Input
                        SPTextField(
                            value = uiState.fullName,
                            onValueChange = onFullNameChanged,
                            label = stringResource(R.string.full_name),
                            placeholder = "Aarav Sharma",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Email Field (Read-only)
                        SPTextField(
                            value = uiState.email,
                            onValueChange = {},
                            label = stringResource(R.string.email_label),
                            placeholder = "email@college.edu",
                            enabled = false,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SPTextField(
                            value = uiState.bio,
                            onValueChange = onBioChanged,
                            label = stringResource(R.string.bio_label),
                            placeholder = stringResource(R.string.bio_placeholder),
                            singleLine = false,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SPTextField(
                            value = uiState.phone,
                            onValueChange = onPhoneChanged,
                            label = stringResource(R.string.phone_label),
                            placeholder = "+91 9876543210",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SPTextField(
                            value = uiState.linkedinUrl,
                            onValueChange = onLinkedinUrlChanged,
                            label = stringResource(R.string.linkedin_url_label),
                            placeholder = "https://linkedin.com/in/your-profile",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SPTextField(
                            value = uiState.githubUrl,
                            onValueChange = onGithubUrlChanged,
                            label = stringResource(R.string.github_url_label),
                            placeholder = "https://github.com/username",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SPTextField(
                            value = uiState.portfolioUrl,
                            onValueChange = onPortfolioUrlChanged,
                            label = stringResource(R.string.portfolio_url_label),
                            placeholder = "https://your-portfolio.dev",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SPTextField(
                            value = uiState.skillsText,
                            onValueChange = onSkillsChanged,
                            label = stringResource(R.string.skills_label_with_note),
                            placeholder = stringResource(R.string.skills_placeholder),
                            singleLine = false,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Target Role Dropdown Selector
                        RoleDropdownSelector(
                            label = stringResource(R.string.target_role_label),
                            selectedValue = uiState.targetRole,
                            options = uiState.roleOptions,
                            onOptionSelected = onTargetRoleSelected
                        )

                        if (uiState.targetRole == "Other") {
                            Spacer(modifier = Modifier.height(12.dp))
                            SPTextField(
                                value = uiState.customTargetRole,
                                onValueChange = onCustomTargetRoleChanged,
                                label = stringResource(R.string.specify_target_role),
                                placeholder = "e.g. Embedded Systems Engineer",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Save Changes Button
                        val buttonState = when {
                            uiState.isSaving -> StatefulButtonState.LOADING
                            uiState.isSuccess -> StatefulButtonState.SUCCESS
                            uiState.errorMessage != null && !uiState.isSaving -> StatefulButtonState.ERROR
                            else -> StatefulButtonState.IDLE
                        }

                        StatefulButton(
                            text = stringResource(R.string.save_changes),
                            onClick = onSaveClick,
                            modifier = Modifier.fillMaxWidth(),
                            loadingText = "Saving...",
                            successText = "Saved",
                            errorText = "Retry",
                            state = buttonState,
                            onErrorClick = onSaveClick,
                            enabled = !uiState.isLoading
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditProfileScreenPreview() {
    SkillPilotTheme {
        EditProfileScreenContent(
            uiState = EditProfileUiState(isLoading = false),
            onFullNameChanged = {},
            onBioChanged = {},
            onPhoneChanged = {},
            onLinkedinUrlChanged = {},
            onGithubUrlChanged = {},
            onPortfolioUrlChanged = {},
            onSkillsChanged = {},
            onTargetRoleSelected = {},
            onCustomTargetRoleChanged = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
