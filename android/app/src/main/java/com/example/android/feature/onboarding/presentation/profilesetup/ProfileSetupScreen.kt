package com.example.android.feature.onboarding.presentation.profilesetup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Star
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.ui.components.BadgeTone
import com.example.android.core.ui.components.FormSkeleton
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPCard
import com.example.android.core.ui.components.SPTextField
import com.example.android.core.ui.components.StatusBadge
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing

@Composable
fun ProfileSetupScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileSetupViewModel = hiltViewModel(),
    onContinueClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileSetupScreenContent(
        uiState = uiState,
        onFullNameChanged = viewModel::onFullNameChanged,
        onCollegeSelected = viewModel::onCollegeSelected,
        onBranchSelected = viewModel::onBranchSelected,
        onSemesterSelected = viewModel::onSemesterSelected,
        onTargetRoleSelected = viewModel::onTargetRoleSelected,
        onCustomTargetRoleChanged = viewModel::onCustomTargetRoleChanged,
        onContinueClick = { viewModel.saveProfile(onContinueClick) },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreenContent(
    uiState: ProfileSetupUiState,
    onFullNameChanged: (String) -> Unit,
    onCollegeSelected: (String) -> Unit,
    onBranchSelected: (String) -> Unit,
    onSemesterSelected: (String) -> Unit,
    onTargetRoleSelected: (String) -> Unit,
    onCustomTargetRoleChanged: (String) -> Unit,
    onContinueClick: () -> Unit,
    onBackClick: () -> Unit,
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    StatusBadge(
                        text = stringResource(R.string.step_one_of_one),
                        tone = BadgeTone.Neutral
                    )

                    Spacer(modifier = Modifier.size(42.dp))
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.xl, vertical = 16.dp)
                ) {
                    SPButton(
                        text = stringResource(R.string.continue_button),
                        onClick = onContinueClick,
                        isLoading = uiState.isLoading || uiState.isPrefilling,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    )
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
                .padding(horizontal = Spacing.xl, vertical = Spacing.md)
        ) {
            // Immersive Header Section
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.profile_setup_title),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.a_little_about_you),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = uiState.isPrefilling,
                transitionSpec = {
                    fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                    fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                },
                label = "ProfileSetupLoadingTransition"
            ) { isPrefilling ->
                if (isPrefilling) {
                    FormSkeleton(fieldCount = 5)
                } else {
                    // Single Long Immersive Card enclosing Personal, Academic, and Career particulars
                    SPCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            // Section 1: Personal Particulars
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "Personal Particulars",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                SPTextField(
                                    value = uiState.fullName,
                                    onValueChange = onFullNameChanged,
                                    label = stringResource(R.string.full_name),
                                    placeholder = "Aarav Sharma",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Section 2: Academic Particulars
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.School,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "Academic Particulars",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.college_label),
                                    selectedValue = uiState.college,
                                    options = uiState.collegeOptions,
                                    onOptionSelected = onCollegeSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.branch_label),
                                    selectedValue = uiState.branch,
                                    options = uiState.branchOptions,
                                    onOptionSelected = onBranchSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.semester_label),
                                    selectedValue = uiState.semester,
                                    options = uiState.semesterOptions,
                                    onOptionSelected = onSemesterSelected
                                )
                            }

                            // Section 3: Career Goals
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Star,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "Career Goals",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.target_role_label),
                                    selectedValue = uiState.targetRole,
                                    options = uiState.roleOptions,
                                    onOptionSelected = onTargetRoleSelected
                                )

                                if (uiState.targetRole == "Other") {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    SPTextField(
                                        value = uiState.customTargetRole,
                                        onValueChange = onCustomTargetRoleChanged,
                                        label = stringResource(R.string.specify_target_role),
                                        placeholder = "e.g. Embedded Systems Engineer",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileSetupScreenPreview() {
    SkillPilotTheme {
        ProfileSetupScreenContent(
            uiState = ProfileSetupUiState(isPrefilling = false),
            onFullNameChanged = {},
            onCollegeSelected = {},
            onBranchSelected = {},
            onSemesterSelected = {},
            onTargetRoleSelected = {},
            onCustomTargetRoleChanged = {},
            onContinueClick = {},
            onBackClick = {}
        )
    }
}
