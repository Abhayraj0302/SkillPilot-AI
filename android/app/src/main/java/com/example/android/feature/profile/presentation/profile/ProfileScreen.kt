package com.example.android.feature.profile.presentation.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Logout
import com.example.android.core.ui.components.BadgeTone
import com.example.android.core.ui.components.StatusBadge
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.ui.text.style.TextAlign
import com.example.android.core.ui.components.SPButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.InlineErrorNotice
import com.example.android.core.ui.components.LoadingView
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.ProfileHeaderCard
import com.example.android.core.ui.components.ProfileSkeleton
import com.example.android.core.ui.components.ProfileNavigationItem
import com.example.android.core.ui.components.ResumeUploadCard
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPCard
import com.example.android.core.ui.theme.RobotoMono
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.core.util.FeatureFlags
import com.example.android.feature.auth.presentation.session.SessionViewModel
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.presentation.components.ProfileSyncStatusBanner

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
    sessionViewModel: SessionViewModel = hiltViewModel(),
    onNavigateToRoute: (String) -> Unit = {},
    onLoggedOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }

    if (isLoggingOut) {
        LoadingView(modifier = modifier.fillMaxSize())
    } else {
        ProfileScreenContent(
            uiState = uiState,
            onNavigateToRoute = onNavigateToRoute,
            onLogoutClick = { showLogoutDialog = true },
            onRetryClick = viewModel::retryRefresh,
            onRetrySync = viewModel::retryFailedSync,
            onUploadResume = { fileName, fileUri ->
                viewModel.updateResume(fileName, fileUri)
            },
            modifier = modifier
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.log_out_confirmation_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.log_out_confirmation_message),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SPButton(
                        text = stringResource(R.string.log_out),
                        onClick = {
                            showLogoutDialog = false
                            isLoggingOut = true
                            sessionViewModel.logout(onSuccess = onLoggedOut)
                        },
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    )

                    SPButton(
                        text = stringResource(R.string.cancel),
                        onClick = { showLogoutDialog = false },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenContent(
    uiState: ProfileUiState,
    modifier: Modifier = Modifier,
    onNavigateToRoute: (String) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onRetrySync: () -> Unit = {},
    onUploadResume: (fileName: String, fileUri: String?) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val profile = uiState.profile

    var showResumeOptionsSheet by remember { mutableStateOf(false) }
    var showUploadSourceSheet by remember { mutableStateOf(false) }

    val drivePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = getFileNameFromUri(context, it) ?: "Google_Drive_Resume.pdf"
            onUploadResume(fileName, it.toString())
            Toast.makeText(context, "Resume uploaded from Google Drive: $fileName", Toast.LENGTH_SHORT).show()
        }
    }

    val downloadsPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = getFileNameFromUri(context, it) ?: "Uploaded_Resume.pdf"
            onUploadResume(fileName, it.toString())
            Toast.makeText(context, "Resume uploaded: $fileName", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = Spacing.xl, vertical = Spacing.sm)
        ) {
            // Headline
            Text(
                text = stringResource(R.string.profile_headline),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    if (initialState.isLoading || targetState.isLoading) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                                fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                    }
                },
                contentKey = { state ->
                    when {
                        state.profile == null && state.isLoading -> 0
                        state.profile == null && state.errorMessage != null -> 1
                        state.profile == null -> 2
                        else -> 3
                    }
                },
                label = "ProfileContentTransition"
            ) { currentState ->
                val currentProfile = currentState.profile
                when {
                    currentProfile == null && currentState.isLoading -> {
                        ProfileSkeleton()
                    }

                    currentProfile == null && currentState.errorMessage != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorView(
                                message = currentState.errorMessage,
                                onRetry = onRetryClick
                            )
                        }
                    }

                    currentProfile == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                message = stringResource(R.string.profile_not_found)
                            )
                        }
                    }

                    else -> {
                        val profile = currentProfile
                        val hasUploadedResume = profile.resumeFileName.isNotBlank()

                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            currentState.errorMessage?.let { message ->
                                InlineErrorNotice(message = message, onRetry = onRetryClick)
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            currentState.refreshErrorMessage?.let { message ->
                                InlineErrorNotice(message = message, onRetry = onRetryClick)
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            ProfileSyncStatusBanner(
                                isRefreshing = currentState.isRefreshing,
                                isStale = currentState.isStale,
                                isPendingSync = currentState.isPendingSync,
                                isSyncFailed = currentState.isSyncFailed,
                                onRetrySync = onRetrySync
                            )

                            // 1. Profile Header Hero Card
                            ProfileHeaderCard(
                                profile = profile,
                                onEditClick = { onNavigateToRoute(Routes.EditProfile.route) }
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // 2. Academic Summary Card
                            SPCard(
                                onClick = { onNavigateToRoute(Routes.AcademicDetails.route) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.School,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stringResource(R.string.academic_details_header),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = profile.college.ifBlank { "University / College not set" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "${profile.degree} • ${profile.branch.ifBlank { profile.semester }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        if (profile.cgpa.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            StatusBadge(
                                                text = "CGPA: ${profile.cgpa}",
                                                tone = BadgeTone.Neutral
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // 3. Resume & Documents Card
                            ResumeUploadCard(
                                title = if (hasUploadedResume) {
                                    stringResource(R.string.resume_documents_header)
                                } else {
                                    stringResource(R.string.no_resume_uploaded_title)
                                },
                                subtitle = if (hasUploadedResume) {
                                    "Local file • Tap to view or update"
                                } else {
                                    stringResource(R.string.no_resume_uploaded_subtitle)
                                },
                                uploadedFileName = if (hasUploadedResume) profile.resumeFileName else null,
                                onClick = {
                                    if (hasUploadedResume) {
                                        showResumeOptionsSheet = true
                                    } else {
                                        showUploadSourceSheet = true
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // 4. Account Settings & Navigation List
                            Text(
                                text = stringResource(R.string.account_settings_header),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProfileNavigationItem(
                                    title = stringResource(R.string.edit_profile_label),
                                    icon = Icons.Outlined.Person,
                                    onClick = { onNavigateToRoute(Routes.EditProfile.route) }
                                )

                                ProfileNavigationItem(
                                    title = stringResource(R.string.academic_details_item_label),
                                    icon = Icons.Outlined.School,
                                    onClick = { onNavigateToRoute(Routes.AcademicDetails.route) }
                                )

                                ProfileNavigationItem(
                                    title = stringResource(R.string.privacy_security_label),
                                    icon = Icons.Outlined.Lock,
                                    onClick = { onNavigateToRoute(Routes.Privacy.route) }
                                )

                                ProfileNavigationItem(
                                    title = stringResource(R.string.settings_label),
                                    icon = Icons.Outlined.Settings,
                                    onClick = { onNavigateToRoute(Routes.Settings.route) }
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // Log Out Action Button (Red & White combo)
                            SPButton(
                                text = stringResource(R.string.log_out),
                                onClick = onLogoutClick,
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White,
                                icon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }       }
            }
        }
    }

    // Modal Bottom Sheet 1: Resume Actions (View Resume vs Upload New Resume)
    if (showResumeOptionsSheet && profile != null) {
        ModalBottomSheet(
            onDismissRequest = { showResumeOptionsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp, top = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.resume_options_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = profile.resumeFileName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                // Option 1: View Resume
                OptionItemRow(
                    icon = Icons.Outlined.Visibility,
                    title = stringResource(R.string.view_uploaded_resume),
                    subtitle = stringResource(R.string.view_uploaded_resume_desc),
                    onClick = {
                        showResumeOptionsSheet = false
                        var openedExternally = false
                        val uriString = profile.resumeUri
                        if (!uriString.isNullOrBlank()) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uriString.toUri(), "application/pdf")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(intent)
                                openedExternally = true
                            } catch (_: Exception) {}
                        }
                        if (!openedExternally) {
                            onNavigateToRoute(Routes.Resume.route)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Option 2: Upload New Resume
                OptionItemRow(
                    icon = Icons.Outlined.FileUpload,
                    title = stringResource(R.string.upload_new_resume),
                    subtitle = stringResource(R.string.upload_new_resume_desc),
                    onClick = {
                        showResumeOptionsSheet = false
                        showUploadSourceSheet = true
                    }
                )
            }
        }
    }

    // Modal Bottom Sheet 2: Choose Upload Source (Google Drive vs Downloads / Local Storage)
    if (showUploadSourceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUploadSourceSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp, top = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.choose_upload_source),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.choose_upload_source_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                // Option 1: Google Drive
                OptionItemRow(
                    icon = Icons.Outlined.Cloud,
                    title = stringResource(R.string.upload_from_google_drive),
                    subtitle = stringResource(R.string.upload_from_google_drive_desc),
                    onClick = {
                        showUploadSourceSheet = false
                        drivePickerLauncher.launch("application/pdf")
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Option 2: Downloads / Local Storage
                OptionItemRow(
                    icon = Icons.Outlined.Download,
                    title = stringResource(R.string.upload_from_downloads),
                    subtitle = stringResource(R.string.upload_from_downloads_desc),
                    onClick = {
                        showUploadSourceSheet = false
                        downloadsPickerLauncher.launch("application/pdf")
                    }
                )
            }
        }
    }
}

@Composable
private fun OptionItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getFileNameFromUri(context: Context, uri: Uri): String? {
    var fileName: String? = null
    if (uri.scheme == "content") {
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        fileName = cursor.getString(index)
                    }
                }
            }
        } catch (_: Exception) {}
    }
    if (fileName.isNullOrBlank()) {
        fileName = uri.lastPathSegment?.substringAfterLast('/')
    }
    return fileName
}



@Preview(name = "Profile Content Success", showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenSuccessPreview() {
    SkillPilotTheme {
        ProfileScreenContent(
            uiState = ProfileUiState(
                profile = StudentProfile(
                    fullName = "Aarav Sharma",
                    email = "aarav.sharma@college.edu",
                    college = "Indian Institute of Technology",
                    branch = "Artificial Intelligence & ML",
                    semester = "Semester 4",
                    cgpa = "8.8 / 10.0",
                    targetRole = "ML Engineer",
                    resumeFileName = "Aarav_Sharma_Resume.pdf"
                )
            )
        )
    }
}

@Preview(name = "Profile Content No Resume", showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenNoResumePreview() {
    SkillPilotTheme {
        ProfileScreenContent(
            uiState = ProfileUiState(
                profile = StudentProfile(
                    fullName = "Aarav Sharma",
                    email = "aarav.sharma@college.edu",
                    college = "Indian Institute of Technology",
                    branch = "Artificial Intelligence & ML",
                    semester = "Semester 4",
                    cgpa = "8.8 / 10.0",
                    targetRole = "ML Engineer",
                    resumeFileName = ""
                )
            )
        )
    }
}

@Preview(name = "Profile Content Loading", showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenLoadingPreview() {
    SkillPilotTheme {
        ProfileScreenContent(
            uiState = ProfileUiState(isLoading = true)
        )
    }
}

@Preview(name = "Profile Content Error", showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenErrorPreview() {
    SkillPilotTheme {
        ProfileScreenContent(
            uiState = ProfileUiState(
                isLoading = false,
                errorMessage = "Failed to load profile details"
            )
        )
    }
}

@Preview(name = "Profile Content Empty", showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenEmptyPreview() {
    SkillPilotTheme {
        ProfileScreenContent(
            uiState = ProfileUiState(isLoading = false, profile = null)
        )
    }
}
