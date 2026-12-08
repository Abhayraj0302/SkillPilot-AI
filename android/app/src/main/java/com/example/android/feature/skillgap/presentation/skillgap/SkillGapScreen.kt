package com.example.android.feature.skillgap.presentation.skillgap

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MoreVert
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.MatchStatus
import com.example.android.core.ui.components.SkillGapItemCard
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.components.rememberCountUp
import com.example.android.core.ui.theme.RobotoMono
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.skillPilotColors
import com.example.android.feature.skillgap.domain.model.GapItem

@Composable
fun SkillGapScreen(
    modifier: Modifier = Modifier,
    viewModel: SkillGapViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SkillGapScreenContent(
        uiState = uiState,
        modifier = modifier,
        onBackClick = onNavigateBack,
        onRetryClick = viewModel::loadData
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillGapScreenContent(
    uiState: SkillGapUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    val animatedMatchedCount by rememberCountUp(target = uiState.matchedCount)
    val animatedPartialCount by rememberCountUp(target = uiState.partialCount)
    val animatedMissingCount by rememberCountUp(target = uiState.missingCount)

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
                        text = stringResource(R.string.your_skill_gaps_title),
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
                start = 24.dp,
                end = 24.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoading -> {
                    item(key = "loading_header") {
                        SkeletonBlock(
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        )
                    }
                    items(
                        count = 3,
                        key = { "skeleton_$it" }
                    ) {
                        SkeletonBlock(
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                        )
                    }
                }

                uiState.errorMessage != null -> {
                    item(key = "error") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorView(
                                message = uiState.errorMessage,
                                onRetry = onRetryClick
                            )
                        }
                    }
                }

                uiState.items.isEmpty() -> {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                message = stringResource(R.string.no_skill_gaps_available)
                            )
                        }
                    }
                }

                else -> {
                    item(key = "header") {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))

                            // Headline
                            Text(
                                text = stringResource(R.string.readiness_headline_format, uiState.targetRole),
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.semantics { heading() }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // AI Generated Badge Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.skillPilotColors.chipNeutral
                                ) {
                                    Text(
                                        text = stringResource(R.string.ai_generated),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = stringResource(R.string.medium_confidence),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = stringResource(R.string.why_this),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(
                                            role = Role.Button,
                                            onClickLabel = stringResource(R.string.why_this_click_label)
                                        ) { /* Handle why this click */ }
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Metrics Summary Pills Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Matched Pill
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = animatedMatchedCount.toString(),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontFamily = RobotoMono,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.matched_label),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                // Partial Pill
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = animatedPartialCount.toString(),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontFamily = RobotoMono,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.partial_label),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Missing Pill
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = animatedMissingCount.toString(),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontFamily = RobotoMono,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.missing_label),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    items(
                        items = uiState.items,
                        key = { it.id }
                    ) { gap ->
                        SkillGapItemCard(
                            skillName = gap.name,
                            evidenceStatus = gap.evidenceStatus,
                            matchStatus = gap.matchStatus,
                            modifier = Modifier.animateItem()
                        )
                    }

                    item(key = "footer") {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))

                            // Info Note Card
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.missing_evidence_note),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Skill Gap Success", showBackground = true, showSystemUi = true)
@Composable
fun SkillGapScreenSuccessPreview() {
    SkillPilotTheme {
        SkillGapScreenContent(
            uiState = SkillGapUiState(
                targetRole = "ML Engineer",
                matchedCount = 2,
                partialCount = 1,
                missingCount = 2,
                items = listOf(
                    GapItem("1", "Python", "Verified", MatchStatus.MATCHED),
                    GapItem("2", "Scikit learn", "Verified", MatchStatus.MATCHED),
                    GapItem("3", "Statistics", "Assessed", MatchStatus.PARTIAL),
                    GapItem("4", "SQL", "Self-reported", MatchStatus.MISSING),
                    GapItem("5", "MLOps", "Self-reported", MatchStatus.MISSING)
                )
            )
        )
    }
}

@Preview(name = "Skill Gap Loading", showBackground = true, showSystemUi = true)
@Composable
fun SkillGapScreenLoadingPreview() {
    SkillPilotTheme {
        SkillGapScreenContent(
            uiState = SkillGapUiState(isLoading = true)
        )
    }
}

@Preview(name = "Skill Gap Error", showBackground = true, showSystemUi = true)
@Composable
fun SkillGapScreenErrorPreview() {
    SkillPilotTheme {
        SkillGapScreenContent(
            uiState = SkillGapUiState(errorMessage = "Failed to run analysis")
        )
    }
}

@Preview(name = "Skill Gap Empty", showBackground = true, showSystemUi = true)
@Composable
fun SkillGapScreenEmptyPreview() {
    SkillPilotTheme {
        SkillGapScreenContent(
            uiState = SkillGapUiState(items = emptyList())
        )
    }
}
