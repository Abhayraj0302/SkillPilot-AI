package com.example.android.feature.profile.presentation.academicdetails

import android.widget.Toast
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
import androidx.compose.material.icons.outlined.School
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
import com.example.android.core.ui.components.BadgeTone
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.FormSkeleton
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPCard
import com.example.android.core.ui.components.StatefulButton
import com.example.android.core.ui.components.StatefulButtonState
import com.example.android.core.ui.components.StatusBadge
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.core.util.isNetworkAvailable
import com.example.android.feature.profile.presentation.components.ProfileSyncStatusBanner

@Composable
fun AcademicDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: AcademicDetailsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    AcademicDetailsScreenContent(
        uiState = uiState,
        onCollegeSelected = viewModel::onCollegeSelected,
        onDegreeSelected = viewModel::onDegreeSelected,
        onBranchSelected = viewModel::onBranchSelected,
        onSemesterSelected = viewModel::onSemesterSelected,
        onGraduationYearSelected = viewModel::onGraduationYearSelected,
        onSaveClick = {
            if (!isNetworkAvailable(context)) {
                Toast.makeText(
                    context,
                    "Your profile will be updated once you have a valid internet connection.",
                    Toast.LENGTH_LONG
                ).show()
            }
            viewModel.saveAcademicDetails(onNavigateBack)
        },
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onCancelClick,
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

                    Text(
                        text = stringResource(R.string.academic_details_item_label),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .semantics { heading() }
                    )

                    Spacer(modifier = Modifier.size(42.dp))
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
            if (uiState.errorMessage != null && !uiState.hasCachedData) {
                ErrorView(message = uiState.errorMessage ?: "", onRetry = onRetryRefresh)
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (uiState.hasCachedData) {
                ProfileSyncStatusBanner(
                    isRefreshing = uiState.isRefreshing,
                    isStale = uiState.isStale,
                    isPendingSync = uiState.isPendingSync,
                    isSyncFailed = uiState.isSyncFailed,
                    onRetrySync = onRetrySync
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            AnimatedContent(
                targetState = uiState.isLoading,
                transitionSpec = {
                    fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                    fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                },
                label = "AcademicDetailsLoadingTransition"
            ) { isLoading ->
                if (isLoading) {
                    FormSkeleton(fieldCount = 5)
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Academic Summary Overview Card
                        SPCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.School,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiState.college.ifBlank { "Select College" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = "${uiState.degree} • ${uiState.branch.ifBlank { "Specialization" }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    StatusBadge(
                                        text = "${uiState.semester} (Grad: ${uiState.graduationYear})",
                                        tone = BadgeTone.Neutral
                                    )
                                }
                            }
                        }

                        // Academic Particulars Card
                        SPCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Academic Particulars",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.college_label),
                                    selectedValue = uiState.college,
                                    options = uiState.collegeOptions,
                                    onOptionSelected = onCollegeSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.degree_label),
                                    selectedValue = uiState.degree,
                                    options = uiState.degreeOptions,
                                    onOptionSelected = onDegreeSelected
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
                                    label = stringResource(R.string.graduation_semester_label),
                                    selectedValue = uiState.semester,
                                    options = uiState.semesterOptions,
                                    onOptionSelected = onSemesterSelected
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                RoleDropdownSelector(
                                    label = stringResource(R.string.graduation_year_label),
                                    selectedValue = uiState.graduationYear,
                                    options = uiState.graduationYearOptions,
                                    onOptionSelected = onGraduationYearSelected
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Action Buttons
                        val buttonState = when {
                            uiState.isSaving -> StatefulButtonState.LOADING
                            uiState.isSuccess -> StatefulButtonState.SUCCESS
                            uiState.errorMessage != null && !uiState.isSaving -> StatefulButtonState.ERROR
                            else -> StatefulButtonState.IDLE
                        }

                        StatefulButton(
                            text = stringResource(R.string.save_academic_details),
                            onClick = onSaveClick,
                            modifier = Modifier.fillMaxWidth(),
                            loadingText = "Saving Academic Details...",
                            successText = "Details Saved",
                            errorText = "Retry Save",
                            state = buttonState,
                            onErrorClick = onSaveClick,
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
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
