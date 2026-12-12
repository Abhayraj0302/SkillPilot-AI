package com.example.android.feature.profile.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileSyncStatusBanner(
    isRefreshing: Boolean,
    isStale: Boolean,
    isPendingSync: Boolean,
    isSyncFailed: Boolean,
    onRetrySync: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (isSyncFailed || isPendingSync || isRefreshing || isStale) {
        Text(
            text = "Details will be updated and refreshed when you connect back to the internet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(bottom = 16.dp)
        )
    }
}
