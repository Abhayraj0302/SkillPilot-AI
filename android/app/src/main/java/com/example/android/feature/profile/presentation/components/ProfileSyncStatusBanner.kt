package com.example.android.feature.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileSyncStatusBanner(
    isRefreshing: Boolean,
    isStale: Boolean,
    isPendingSync: Boolean,
    isSyncFailed: Boolean,
    onRetrySync: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isSyncFailed -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Profile changes could not sync. Your local copy is retained.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onRetrySync) {
                    Text(text = "Retry")
                }
            }
        }

        isPendingSync || isRefreshing || isStale -> {
            Text(
                text = when {
                    isPendingSync -> "Changes saved on this device and awaiting sync."
                    isRefreshing -> "Refreshing saved profile…"
                    else -> "Showing saved profile data; refresh is needed."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = modifier.padding(bottom = 16.dp)
            )
        }
    }
}