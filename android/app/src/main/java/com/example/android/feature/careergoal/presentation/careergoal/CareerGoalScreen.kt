package com.example.android.feature.careergoal.presentation.careergoal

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.theme.SkillPilotTheme

@Composable
fun CareerGoalScreen(
    modifier: Modifier = Modifier,
    viewModel: CareerGoalViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CareerGoalScreenContent(
        uiState = uiState,
        modifier = modifier,
        onBackClick = onNavigateBack,
        onRoleSelected = viewModel::selectRole,
        onJobDescriptionChanged = viewModel::updateJobDescription,
        onAnalyseSkillGapsClick = {
            onNavigateToRoute(Routes.SkillGap.route)
        },
        onRetryClick = viewModel::loadData
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerGoalScreenContent(
    uiState: CareerGoalUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onRoleSelected: (String) -> Unit = {},
    onJobDescriptionChanged: (String) -> Unit = {},
    onAnalyseSkillGapsClick: () -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(uiState.selectedTab) {
        if (uiState.selectedTab == TargetTab.JOB_DESCRIPTION) {
            focusRequester.requestFocus()
        }
    }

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

                    Text(
                        text = stringResource(R.string.choose_your_target_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        modifier = Modifier.semantics { heading() }
                    )

                    Spacer(modifier = Modifier.size(42.dp))
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    SkeletonBlock(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                    SkeletonBlock(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                }
            }

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorView(
                        message = uiState.errorMessage,
                        onRetry = onRetryClick
                    )
                }
            }

            uiState.availableRoles.isEmpty() && uiState.jobDescriptionText.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        message = stringResource(R.string.no_career_goals_available)
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(innerPadding)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Headline
                    Text(
                        text = stringResource(R.string.where_do_you_want_to_go_headline),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        modifier = Modifier.semantics { heading() }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Subtitle
                    Text(
                        text = stringResource(R.string.where_do_you_want_to_go_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Select a Role Dropdown
                    RoleDropdownSelector(
                        label = stringResource(R.string.select_a_role_label),
                        selectedValue = uiState.selectedRole,
                        options = uiState.availableRoles,
                        onOptionSelected = onRoleSelected,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Job Description Input Box Section
                    Text(
                        text = stringResource(R.string.or_paste_job_description_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = uiState.jobDescriptionText,
                        onValueChange = onJobDescriptionChanged,
                        shape = RoundedCornerShape(24.dp),
                        minLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Disclaimer Hint
                    Text(
                        text = stringResource(R.string.job_description_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Primary Action Button: "Analyse my skill gaps"
                    SPButton(
                        text = stringResource(R.string.analyse_my_skill_gaps),
                        onClick = onAnalyseSkillGapsClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Preview(name = "Career Goal Success", showBackground = true, showSystemUi = true)
@Composable
fun CareerGoalScreenSuccessPreview() {
    SkillPilotTheme {
        CareerGoalScreenContent(
            uiState = CareerGoalUiState(
                availableRoles = listOf("Machine Learning Engineer", "Android Developer"),
                selectedRole = "Machine Learning Engineer",
                jobDescriptionText = "ML Intern NovaTech\n\nPython, pandas and SQL. Understanding of statistics and model evaluation. Build reproducible ML pipelines."
            )
        )
    }
}

@Preview(name = "Career Goal Loading", showBackground = true, showSystemUi = true)
@Composable
fun CareerGoalScreenLoadingPreview() {
    SkillPilotTheme {
        CareerGoalScreenContent(
            uiState = CareerGoalUiState(isLoading = true)
        )
    }
}

@Preview(name = "Career Goal Error", showBackground = true, showSystemUi = true)
@Composable
fun CareerGoalScreenErrorPreview() {
    SkillPilotTheme {
        CareerGoalScreenContent(
            uiState = CareerGoalUiState(errorMessage = "Network connection failed")
        )
    }
}

@Preview(name = "Career Goal Empty", showBackground = true, showSystemUi = true)
@Composable
fun CareerGoalScreenEmptyPreview() {
    SkillPilotTheme {
        CareerGoalScreenContent(
            uiState = CareerGoalUiState(availableRoles = emptyList(), jobDescriptionText = "")
        )
    }
}
