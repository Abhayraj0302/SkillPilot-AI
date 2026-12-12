package com.example.android.feature.profile.presentation.academicdetails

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.android.core.ui.components.BadgeTone
import com.example.android.core.ui.components.FormSkeleton
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.StatefulButton
import com.example.android.core.ui.components.StatefulButtonState
import com.example.android.core.ui.components.StatusBadge
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.skillPilotColors
import com.example.android.feature.profile.presentation.components.ProfileSyncStatusBanner

@Composable
fun AcademicDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: AcademicDetailsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AcademicDetailsScreenContent(
        uiState = uiState,
        onCollegeSelected = viewModel::onCollegeSelected,
        onDegreeSelected = viewModel::onDegreeSelected,
        onBranchSelected = viewModel::onBranchSelected,
        onSemesterSelected = viewModel::onSemesterSelected,
        onGraduationYearSelected = viewModel::onGraduationYearSelected,
        onSaveClick = { viewModel.saveAcademicDetails(onNavigateBack) },
        onRetryRefresh = viewModel::retryRefresh,
        onRetrySync = viewModel::retryFailedSync,
        onCancelClick = onNavigateBack,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicDetailsScreenContent(
    uiState: AcademicDetailsUiState,
    onCollegeSelected: (String) -> Unit,
    onDegreeSelected: (String) -> Unit,
    onBranchSelected: (String) -> Unit,
    onSemesterSelected: (String) -> Unit,
    onGraduationYearSelected: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryRefresh: () -> Unit = {},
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
                                contentDescription = stringResource(R.string.back),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.academic_details_title),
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
                // Headline & Subtitle
                Text(
                    text = stringResource(R.string.academic_details_headline),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.academic_details_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (uiState.isLoading) {
                    FormSkeleton(fieldCount = 5)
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

                    if (uiState.hasCachedData) {
                        ProfileSyncStatusBanner(
                            isRefreshing = uiState.isRefreshing,
                            isStale = uiState.isStale,
                            isPendingSync = uiState.isPendingSync,
                            isSyncFailed = uiState.isSyncFailed,
                            onRetrySync = onRetrySync
                        )
                    }
                    uiState.refreshErrorMessage?.let { refreshError ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = refreshError,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onRetryRefresh) {
                                Text(text = "Retry")
                            }
                        }
                    }

                    // Academic Summary Overview Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.skillPilotColors.avatar,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.School,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.college.ifBlank { "Select College" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "${uiState.degree} • ${uiState.branch.ifBlank { "Specialization" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                StatusBadge(
                                    text = "${uiState.semester} (Grad: ${uiState.graduationYear})",
                                    tone = BadgeTone.Neutral
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 1. College Dropdown Selector
                    RoleDropdownSelector(
                        label = stringResource(R.string.college_label),
                        selectedValue = uiState.college,
                        options = uiState.collegeOptions,
                        onOptionSelected = onCollegeSelected
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Degree Dropdown Selector
                    RoleDropdownSelector(
                        label = stringResource(R.string.degree_label),
                        selectedValue = uiState.degree,
                        options = uiState.degreeOptions,
                        onOptionSelected = onDegreeSelected
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Branch Dropdown Selector
                    RoleDropdownSelector(
                        label = stringResource(R.string.branch_label),
                        selectedValue = uiState.branch,
                        options = uiState.branchOptions,
                        onOptionSelected = onBranchSelected
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Graduation Semester Dropdown Selector
                    RoleDropdownSelector(
                        label = stringResource(R.string.graduation_semester_label),
                        selectedValue = uiState.semester,
                        options = uiState.semesterOptions,
                        onOptionSelected = onSemesterSelected
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Expected Graduation Year Dropdown Selector
                    RoleDropdownSelector(
                        label = stringResource(R.string.graduation_year_label),
                        selectedValue = uiState.graduationYear,
                        options = uiState.graduationYearOptions,
                        onOptionSelected = onGraduationYearSelected
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // Action Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                val buttonState = when {
                    uiState.isSaving -> StatefulButtonState.LOADING
                    uiState.isSuccess -> StatefulButtonState.SUCCESS
                    uiState.errorMessage != null -> StatefulButtonState.ERROR
                    else -> StatefulButtonState.IDLE
                }

                StatefulButton(
                    text = stringResource(R.string.save_academic_details),
                    onClick = onSaveClick,
                    modifier = Modifier.fillMaxWidth(),
                    loadingText = "Saving...",
                    successText = "Saved",
                    errorText = "Retry",
                    state = buttonState,
                    onErrorClick = onSaveClick,
                    enabled = !uiState.isLoading
                )

                SPButton(
                    text = stringResource(R.string.cancel),
                    onClick = onCancelClick,
                    isOutlined = true,
                    enabled = !uiState.isSaving && !uiState.isSuccess,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AcademicDetailsScreenPreview() {
    SkillPilotTheme {
        AcademicDetailsScreenContent(
            uiState = AcademicDetailsUiState(
                isLoading = false,
                college = "Sahyadri Institute of Technology",
                degree = "B.Tech",
                branch = "B.Tech Artificial Intelligence",
                semester = "Semester 4",
                graduationYear = "2026"
            ),
            onCollegeSelected = {},
            onDegreeSelected = {},
            onBranchSelected = {},
            onSemesterSelected = {},
            onGraduationYearSelected = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
