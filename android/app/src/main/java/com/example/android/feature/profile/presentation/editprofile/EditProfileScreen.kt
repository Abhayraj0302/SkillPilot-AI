package com.example.android.feature.profile.presentation.editprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPTextField
import com.example.android.core.ui.theme.SkillPilotTheme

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
        onYearOfStudySelected = viewModel::onYearOfStudySelected,
        onTargetRoleSelected = viewModel::onTargetRoleSelected,
        onCustomTargetRoleChanged = viewModel::onCustomTargetRoleChanged,
        onSaveClick = { viewModel.saveProfile(onNavigateBack) },
        onCancelClick = onNavigateBack,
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
    onYearOfStudySelected: (String) -> Unit,
    onTargetRoleSelected: (String) -> Unit,
    onCustomTargetRoleChanged: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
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
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onCancelClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.cancel),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.edit_profile_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )

                    Spacer(modifier = Modifier.size(40.dp))
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Header
                Text(
                    text = stringResource(R.string.edit_profile_headline),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    if (uiState.errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    // Full Name Input Field
                    SPTextField(
                        value = uiState.fullName,
                        onValueChange = onFullNameChanged,
                        label = stringResource(R.string.full_name),
                        placeholder = "e.g. Aarav Sharma",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Email Address Input Field (Read-only)
                    SPTextField(
                        value = uiState.email,
                        onValueChange = {},
                        label = stringResource(R.string.email_label),
                        placeholder = "e.g. aarav.sharma@college.edu",
                        enabled = false,
                        readOnly = true,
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
                        selectedValue = uiState.yearOfStudy,
                        options = uiState.yearOptions,
                        onOptionSelected = onYearOfStudySelected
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
                }
            }

            // Action Buttons (Save & Cancel)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                SPButton(
                    text = stringResource(R.string.save_changes),
                    onClick = onSaveClick,
                    enabled = !uiState.isLoading,
                    isLoading = uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                SPButton(
                    text = stringResource(R.string.cancel),
                    onClick = onCancelClick,
                    isOutlined = true,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditProfileScreenPreview() {
    SkillPilotTheme {
        EditProfileScreenContent(
            uiState = EditProfileUiState(
                fullName = "Aarav Sharma",
                email = "aarav.sharma@college.edu",
                college = "Indian Institute of Technology",
                branch = "B.Tech Artificial Intelligence",
                yearOfStudy = "Semester 4",
                targetRole = "ML Engineer"
            ),
            onFullNameChanged = {},
            onCollegeSelected = {},
            onBranchSelected = {},
            onYearOfStudySelected = {},
            onTargetRoleSelected = {},
            onCustomTargetRoleChanged = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
