package com.example.android.feature.settings.presentation.settings

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.ProfileNavigationItem
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPCard
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    SettingsScreenContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onNavigateToRoute = onNavigateToRoute,
        onToggleJobAlerts = viewModel::toggleJobAlerts,
        onToggleRoadmapReminders = viewModel::toggleRoadmapReminders,
        onToggleAssessmentAlerts = viewModel::toggleAssessmentAlerts,
        onToggleAiPersonalization = viewModel::toggleAiPersonalization,
        onToggleAutoSync = viewModel::toggleAutoSync,
        onToggleDarkMode = viewModel::toggleDarkMode,
        onToggleCompactMode = viewModel::toggleCompactMode,
        onToggleHaptics = viewModel::toggleHaptics,
        onToggleDownloadOverWifiOnly = viewModel::toggleDownloadOverWifiOnly,
        onClearCache = {
            viewModel.clearAppCache {
                Toast.makeText(context, "App cache cleared successfully", Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {},
    onToggleJobAlerts: () -> Unit = {},
    onToggleRoadmapReminders: () -> Unit = {},
    onToggleAssessmentAlerts: () -> Unit = {},
    onToggleAiPersonalization: () -> Unit = {},
    onToggleAutoSync: () -> Unit = {},
    onToggleDarkMode: () -> Unit = {},
    onToggleCompactMode: () -> Unit = {},
    onToggleHaptics: () -> Unit = {},
    onToggleDownloadOverWifiOnly: () -> Unit = {},
    onClearCache: () -> Unit = {}
) {
    val context = LocalContext.current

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
                        onClick = onNavigateBack,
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
                        text = stringResource(R.string.settings_label),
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
            // Section Header: Appearance & Display
            Text(
                text = "Appearance & Display",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            SPCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    SettingToggleRow(
                        icon = Icons.Outlined.DarkMode,
                        title = "Dark Theme",
                        subtitle = "Enable dark appearance across all screens",
                        checked = uiState.isDarkMode,
                        onCheckedChange = { onToggleDarkMode() }
                    )

                    SettingToggleRow(
                        icon = Icons.Outlined.Palette,
                        title = "Compact Card View",
                        subtitle = "Display dense job & skill cards to fit more content",
                        checked = uiState.isCompactMode,
                        onCheckedChange = { onToggleCompactMode() }
                    )

                    SettingToggleRow(
                        icon = Icons.Outlined.Vibration,
                        title = "Haptic Feedback",
                        subtitle = "Vibrate slightly on button presses & milestones",
                        checked = uiState.isHapticsEnabled,
                        onCheckedChange = { onToggleHaptics() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header: Notifications
            Text(
                text = "Notifications & Alerts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            SPCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    SettingToggleRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Job Opportunity Alerts",
                        subtitle = "Notify when new jobs match your target role & skills",
                        checked = uiState.isJobAlertsEnabled,
                        onCheckedChange = { onToggleJobAlerts() }
                    )

                    SettingToggleRow(
                        icon = Icons.Outlined.Psychology,
                        title = "Learning & Roadmap Reminders",
                        subtitle = "Weekly milestone reminders to keep your streak active",
                        checked = uiState.isRoadmapRemindersEnabled,
                        onCheckedChange = { onToggleRoadmapReminders() }
                    )

                    SettingToggleRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Assessment & Quiz Alerts",
                        subtitle = "Get notified when skill assessments are ready",
                        checked = uiState.isAssessmentAlertsEnabled,
                        onCheckedChange = { onToggleAssessmentAlerts() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header: AI & Intelligence
            Text(
                text = "AI & Data Personalization",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            SPCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    SettingToggleRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "AI Opportunity Matching",
                        subtitle = "Tailor job recommendations using your resume & skills",
                        checked = uiState.isAiPersonalizationEnabled,
                        onCheckedChange = { onToggleAiPersonalization() }
                    )

                    SettingToggleRow(
                        icon = Icons.Outlined.Sync,
                        title = "Background Profile Sync",
                        subtitle = "Sync profile evidence when reconnected to internet",
                        checked = uiState.isAutoSyncEnabled,
                        onCheckedChange = { onToggleAutoSync() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header: Network & Data Usage
            Text(
                text = "Network & Data Usage",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            SPCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    SettingToggleRow(
                        icon = Icons.Outlined.Wifi,
                        title = "Download over Wi-Fi Only",
                        subtitle = "Prevent downloading large resume assets on cellular data",
                        checked = uiState.isDownloadOverWifiOnly,
                        onCheckedChange = { onToggleDownloadOverWifiOnly() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header: Storage & Privacy
            Text(
                text = "Storage & Privacy",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileNavigationItem(
                    title = stringResource(R.string.privacy_security_label),
                    icon = Icons.Outlined.Lock,
                    onClick = { onNavigateToRoute(Routes.Privacy.route) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Clear Cache Action Button
            SPButton(
                text = if (uiState.isSaving) "Clearing Cache..." else "Clear App Cache",
                onClick = onClearCache,
                isOutlined = true,
                isLoading = uiState.isSaving,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header: Support & Legal
            Text(
                text = "Support & Legal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileNavigationItem(
                    title = "Help Center & FAQ",
                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                    onClick = {
                        Toast.makeText(context, "Opening Help Center...", Toast.LENGTH_SHORT).show()
                    }
                )

                ProfileNavigationItem(
                    title = "Terms of Service & Policies",
                    icon = Icons.Outlined.Description,
                    onClick = {
                        Toast.makeText(context, "Opening Terms of Service...", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App Version Footer
            Text(
                text = "SkillPilot v1.2.0 • Build 42",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimaryContainer,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    SkillPilotTheme {
        SettingsScreen()
    }
}
