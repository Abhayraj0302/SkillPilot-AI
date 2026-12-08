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
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPTextField
import com.example.android.core.ui.theme.ResumePageBadgeBg
import com.example.android.core.ui.theme.ResumeTextBody
import com.example.android.core.ui.theme.ResumeTextHeader
import com.example.android.core.ui.theme.ResumeTextMuted
import com.example.android.core.ui.theme.ResumeTextSub
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing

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
        onCollegeSelected = viewModel::onCollegeSelected,
        onBranchSelected = viewModel::onBranchSelected,
        onSemesterSelected = viewModel::onSemesterSelected,
        onTargetRoleSelected = viewModel::onTargetRoleSelected,
        onCustomTargetRoleChanged = viewModel::onCustomTargetRoleChanged,
        onSaveClick = { viewModel.saveProfile(onNavigateBack) },
        onCancelClick = onNavigateBack,
        onRetryClick = viewModel::loadProfile,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreenContent(
    uiState: EditProfileUiState,
    onFullNameChanged: (String) -> Unit,
    onCollegeSelected: (String) -> Unit,
    onBranchSelected: (String) -> Unit,
    onSemesterSelected: (String) -> Unit,
    onTargetRoleSelected: (String) -> Unit,
    onCustomTargetRoleChanged: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = {}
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

            AnimatedContent(
                targetState = uiState.isLoading,
                transitionSpec = {
                    fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                    fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                },
                label = "EditProfileLoadingTransition"
            ) { isLoading ->
                if (isLoading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(200.dp))
                    }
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

                        // College Dropdown Selector
                        RoleDropdownSelector(
                            label = stringResource(R.string.college_label),
                            selectedValue = uiState.college,
                            options = uiState.collegeOptions,
                            onOptionSelected = onCollegeSelected
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Branch Dropdown Selector
                        RoleDropdownSelector(
                            label = stringResource(R.string.branch_label),
                            selectedValue = uiState.branch,
                            options = uiState.branchOptions,
                            onOptionSelected = onBranchSelected
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Graduation Semester Dropdown Selector
                        RoleDropdownSelector(
                            label = stringResource(R.string.graduation_semester_label),
                            selectedValue = uiState.semester,
                            options = uiState.semesterOptions,
                            onOptionSelected = onSemesterSelected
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
                        SPButton(
                            text = stringResource(R.string.save_changes),
                            onClick = onSaveClick,
                            isLoading = uiState.isSaving,
                            modifier = Modifier.fillMaxWidth()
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
            uiState = EditProfileUiState(),
            onFullNameChanged = {},
            onCollegeSelected = {},
            onBranchSelected = {},
            onSemesterSelected = {},
            onTargetRoleSelected = {},
            onCustomTargetRoleChanged = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
