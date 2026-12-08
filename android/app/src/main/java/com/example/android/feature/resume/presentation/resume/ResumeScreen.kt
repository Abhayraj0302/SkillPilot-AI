package com.example.android.feature.resume.presentation.resume

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.theme.ResumePageBadgeBg
import com.example.android.core.ui.theme.ResumeTextBody
import com.example.android.core.ui.theme.ResumeTextHeader
import com.example.android.core.ui.theme.ResumeTextMuted
import com.example.android.core.ui.theme.ResumeTextSub
import com.example.android.core.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeScreen(
    modifier: Modifier = Modifier,
    viewModel: ResumeViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val profile = uiState.profile

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Resume Viewer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (profile != null && profile.resumeFileName.isNotBlank()) {
                            Text(
                                text = profile.resumeFileName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (profile != null && !profile.resumeUri.isNullOrBlank()) {
                        IconButton(onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(profile.resumeUri), "application/pdf")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = "Open External PDF"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                    fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                },
                contentKey = { state ->
                    when {
                        state.isLoading -> 0
                        state.error != null -> 1
                        state.profile == null || state.profile.resumeFileName.isBlank() -> 2
                        else -> 3
                    }
                },
                label = "ResumeContentTransition"
            ) { currentState ->
                val currentProfile = currentState.profile
                when {
                    currentState.isLoading -> {
                        SkeletonBlock(
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(500.dp)
                        )
                    }

                    currentState.error != null -> {
                        ErrorView(
                            message = currentState.error ?: "Error loading resume",
                            onRetry = viewModel::loadResume
                        )
                    }

                    currentProfile == null || currentProfile.resumeFileName.isBlank() -> {
                        EmptyState(
                            message = "No resume has been uploaded yet."
                        )
                    }

                    else -> {
                        val profile = currentProfile
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(Spacing.lg),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Description,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(Spacing.lg))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = profile.resumeFileName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(Spacing.xs))
                                            Text(
                                                text = if (profile.resumeUploadedDate.isNotBlank()) profile.resumeUploadedDate else "Uploaded PDF Document",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Simulated PDF Document Viewer Page
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(6.dp, MaterialTheme.shapes.small)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp)
                                ) {
                                    // Resume Document Header
                                    Text(
                                        text = profile.fullName.ifBlank { "Candidate Resume" },
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = ResumeTextHeader
                                    )
                                    Text(
                                        text = "${profile.email} • ${profile.targetRole.ifBlank { "Software Engineer" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResumeTextBody,
                                        modifier = Modifier.padding(top = Spacing.xs)
                                    )

                                    Spacer(modifier = Modifier.height(Spacing.lg))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant)
                                    )
                                    Spacer(modifier = Modifier.height(Spacing.lg))

                                    // Education Section
                                    Text(
                                        text = "EDUCATION",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = profile.college.ifBlank { "Indian Institute of Technology" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ResumeTextSub
                                    )
                                    Text(
                                        text = "${profile.branch} | ${profile.yearOfStudy} (CGPA: ${profile.cgpa})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResumeTextMuted
                                    )

                                    Spacer(modifier = Modifier.height(18.dp))

                                    // Target Role & Skill Summary
                                    Text(
                                        text = "TARGET ROLE & CAPABILITIES",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Primary Target: ${profile.targetRole.ifBlank { "Software Engineer / ML" }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ResumeTextHeader
                                    )
                                    Text(
                                        text = "Verified resume document parsed for SkillPilot AI analysis.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResumeTextBody,
                                        modifier = Modifier.padding(top = Spacing.xs)
                                    )

                                    Spacer(modifier = Modifier.height(28.dp))
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = ResumePageBadgeBg
                                        ) {
                                            Text(
                                                text = "Page 1 of 1 • PDF Preview",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ResumeTextMuted,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(Spacing.xl))

                            // Action buttons: Share Resume
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                            ) {
                                SPButton(
                                    text = "Share Resume",
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Resume of ${currentProfile.fullName}: ${currentProfile.resumeFileName}"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Resume"))
                                    },
                                    isOutlined = true,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = null,
                                            modifier = Modifier.padding(end = Spacing.sm)
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
