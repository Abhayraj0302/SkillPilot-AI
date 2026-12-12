package com.example.android.feature.roadmap.presentation.roadmap

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.android.core.ui.components.SPProgressBar
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.theme.RobotoMono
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
    var selectedPace by remember { mutableStateOf("Standard (12 hrs/wk)") }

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

                            Spacer(modifier = Modifier.height(24.dp))

                            // Market Demand & Career Insights Card
                            MarketDemandInsightCard(
                                targetRole = uiState.selectedTarget ?: "Android Developer"
                            )

                            Spacer(modifier = Modifier.height(20.dp))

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

                            Spacer(modifier = Modifier.height(24.dp))

                            // Suggested targets Section (Dropdown Selector)
                            RoleDropdownSelector(
                                label = stringResource(R.string.suggested_targets_header),
                                selectedValue = uiState.selectedTarget ?: "",
                                options = uiState.suggestedTargets,
                                onOptionSelected = onSelectTarget,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Weekly Pace & Effort Selector Card
                            PaceSelectorCard(
                                selectedPace = selectedPace,
                                onPaceSelected = { selectedPace = it }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Career Roadmap Timeline & Milestones
                            CareerRoadmapTimelineCard(
                                targetRole = uiState.selectedTarget ?: "Android Developer"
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

/**
 * Creative Market Demand & Salary Insights Card
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarketDemandInsightCard(
    targetRole: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Market Intelligence",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "High Demand 🔥",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Target Role: $targetRole",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Avg entry salary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$85k – $115k",
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = RobotoMono,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Your skill match",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "88%",
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = RobotoMono,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Top demanded skills:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Kotlin / Java", "Jetpack Compose", "Coroutines & Flow", "Clean Architecture", "CI/CD").forEach { skill ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = skill,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Weekly Learning Pace Selector Card
 */
@Composable
private fun PaceSelectorCard(
    selectedPace: String,
    onPaceSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val paceOptions = listOf("Light (5 hrs/wk)", "Standard (12 hrs/wk)", "Accelerated (20 hrs/wk)")

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Speed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Weekly Learning Pace",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Select your target commitment to auto-adjust roadmap timelines.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paceOptions.forEach { pace ->
                    val isSelected = pace == selectedPace
                    Surface(
                        onClick = { onPaceSelected(pace) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = pace.split(" ").first(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Career Roadmap Interactive Timeline Card
 */
@Composable
private fun CareerRoadmapTimelineCard(
    targetRole: String,
    modifier: Modifier = Modifier
) {
    var expandedPhase by remember { mutableStateOf<Int?>(0) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Career Milestones",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (targetRole.isNotBlank()) {
                            Text(
                                text = targetRole,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "3 Phases",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            listOf(
                PhaseModel(0, "Phase 1: UI & Architecture Foundation", "Weeks 1–3", 0.85f, listOf("Kotlin Coroutines", "Jetpack Compose", "MVI Architecture")),
                PhaseModel(1, "Phase 2: Data Persistence & Networking", "Weeks 4–6", 0.40f, listOf("Room Database", "Retrofit & KSP", "Sync Manager")),
                PhaseModel(2, "Phase 3: Production Testing & Performance", "Weeks 7–9", 0.0f, listOf("Perfetto Traces", "Baseline Profiles", "CI/CD Deployment"))
            ).forEach { phase ->
                val isExpanded = expandedPhase == phase.index
                Surface(
                    onClick = { expandedPhase = if (isExpanded) null else phase.index },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (phase.progress >= 1f) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = if (phase.progress > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = phase.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = phase.timeline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        if (phase.progress > 0f) {
                            Spacer(modifier = Modifier.height(8.dp))
                            SPProgressBar(progress = phase.progress)
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Text(
                                    text = "Target Focus Skills:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                phase.skills.forEach { skill ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = skill,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PhaseModel(
    val index: Int,
    val title: String,
    val timeline: String,
    val progress: Float,
    val skills: List<String>
)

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
