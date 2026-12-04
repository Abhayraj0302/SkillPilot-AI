package com.example.android.core.ui.components

import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class EvidenceLevel {
    Claimed,
    Observed,
    Assessed
}

@Composable
fun EvidenceBadge(
    level: EvidenceLevel,
    modifier: Modifier = Modifier
) {
    SuggestionChip(
        onClick = {},
        label = { Text(level.name) },
        modifier = modifier
    )
}
