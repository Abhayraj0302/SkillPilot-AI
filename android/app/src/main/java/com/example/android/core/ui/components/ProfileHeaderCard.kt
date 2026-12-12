package com.example.android.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.android.R
import com.example.android.core.ui.theme.skillPilotColors
import com.example.android.feature.profile.domain.model.StudentProfile

@Composable
fun ProfileHeaderCard(
    profile: StudentProfile,
    modifier: Modifier = Modifier,
    onEditClick: (() -> Unit)? = null
) {
    Surface(
        onClick = { onEditClick?.invoke() },
        enabled = onEditClick != null,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Circle
            val initial = profile.fullName.firstOrNull()?.toString()?.uppercase() ?: "A"
            Surface(
                shape = CircleShape,
                color = MaterialTheme.skillPilotColors.avatar,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (profile.semester.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = profile.semester,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (profile.targetRole.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusBadge(
                        text = stringResource(R.string.target_role_prefix, profile.targetRole),
                        tone = BadgeTone.Verified
                    )
                }
            }

            if (onEditClick != null) {
                IconButton(
                    onClick = onEditClick,
                    enabled = false // Click handled by parent surface
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.edit_profile_label),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
