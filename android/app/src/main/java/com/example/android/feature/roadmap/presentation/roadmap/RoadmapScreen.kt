package com.example.android.feature.roadmap.presentation.roadmap

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.OrDivider
import com.example.android.core.ui.components.ResumeUploadCard
import com.example.android.core.ui.components.RoleDropdownSelector
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.core.util.FileUtils

@Composable
fun RoadmapScreen(
    modifier: Modifier = Modifier,
    viewModel: RoadmapViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = FileUtils.getFileName(context, uri) ?: "uploaded_resume.pdf"
            viewModel.setUploadedFileName(fileName)
            onNavigateToRoute(Routes.CareerGoal.route)
        }
    }

    RoadmapScreenContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onSelectTarget = viewModel::selectTarget,
        onUploadResumeClick = {
            filePickerLauncher.launch(
                arrayOf(
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "image/*"
                )
            )
        },
        onContinueWithProfileClick = {
            onNavigateToRoute(Routes.Profile.route)
        },
        onStartAnalysisClick = {
            onNavigateToRoute(Routes.CareerGoal.route)
        },
        onRetryClick = viewModel::loadData,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapScreenContent(
    uiState: RoadmapUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onSelectTarget: (String) -> Unit = {},
    onUploadResumeClick: () -> Unit = {},
    onContinueWithProfileClick: () -> Unit = {},
    onStartAnalysisClick: () -> Unit = {},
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
                        text = stringResource(R.string.ai_career_analysis_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )

                    IconButton(
                        onClick = { /* Handle options */ },
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.more_options),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = Spacing.xl,
                end = Spacing.xl,
                top = innerPadding.calculateTopPadding() + Spacing.md,
                bottom = innerPadding.calculateBottomPadding() + Spacing.xl
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoading -> {
                    item(key = "loading") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            SkeletonBlock(
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )
                            SkeletonBlock(
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            )
                            SkeletonBlock(
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                            )
                        }
                    }
                }

                uiState.errorMessage != null -> {
                    item(key = "error") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorView(
                                message = uiState.errorMessage,
                                onRetry = onRetryClick
                            )
                        }
                    }
                }

                uiState.suggestedTargets.isEmpty() && uiState.uploadedFileName == null -> {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                message = stringResource(R.string.no_suggested_targets)
                            )
                        }
                    }
                }

                else -> {
                    item(key = "content") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))

                            // Subtitle
                            Text(
                                text = stringResource(R.string.ai_career_analysis_subtitle),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            // Upload Resume Dropzone Card
                            ResumeUploadCard(
                                title = stringResource(R.string.upload_your_resume),
                                subtitle = stringResource(R.string.upload_resume_hint),
                                uploadedFileName = uiState.uploadedFileName,
                                onClick = onUploadResumeClick
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // "or" Divider
                            OrDivider(
                                text = stringResource(R.string.or_divider),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Continue with existing profile button
                            SPButton(
                                text = stringResource(R.string.continue_with_existing_profile),
                                onClick = onContinueWithProfileClick,
                                isOutlined = true,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            // Suggested targets Section (Dropdown Selector)
                            RoleDropdownSelector(
                                label = stringResource(R.string.suggested_targets_header),
                                selectedValue = uiState.selectedTarget ?: "",
                                options = uiState.suggestedTargets,
                                onOptionSelected = onSelectTarget,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Privacy Note Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.privacy_secure_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Primary Start Career Analysis Button
                            SPButton(
                                text = stringResource(R.string.start_career_analysis),
                                onClick = onStartAnalysisClick,
                                icon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Roadmap Content Success", showBackground = true, showSystemUi = true)
@Composable
fun RoadmapScreenSuccessPreview() {
    SkillPilotTheme {
        RoadmapScreenContent(
            uiState = RoadmapUiState(
                suggestedTargets = listOf("ML Engineer", "Android Developer", "Data Analyst"),
                selectedTarget = "Android Developer"
            )
        )
    }
}

@Preview(name = "Roadmap Content Loading", showBackground = true, showSystemUi = true)
@Composable
fun RoadmapScreenLoadingPreview() {
    SkillPilotTheme {
        RoadmapScreenContent(
            uiState = RoadmapUiState(isLoading = true)
        )
    }
}

@Preview(name = "Roadmap Content Error", showBackground = true, showSystemUi = true)
@Composable
fun RoadmapScreenErrorPreview() {
    SkillPilotTheme {
        RoadmapScreenContent(
            uiState = RoadmapUiState(errorMessage = "Failed to connect to backend server")
        )
    }
}

@Preview(name = "Roadmap Content Empty", showBackground = true, showSystemUi = true)
@Composable
fun RoadmapScreenEmptyPreview() {
    SkillPilotTheme {
        RoadmapScreenContent(
            uiState = RoadmapUiState(suggestedTargets = emptyList())
        )
    }
}
