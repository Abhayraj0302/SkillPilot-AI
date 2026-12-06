package com.example.android.core.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.skillPilotColors

enum class BadgeTone {
    Verified,
    Assessed,
    Neutral
}

fun badgeToneFor(status: String): BadgeTone {
    return when (status.lowercase()) {
        "verified" -> BadgeTone.Verified
        "assessed" -> BadgeTone.Assessed
        else -> BadgeTone.Neutral
    }
}

@Composable
fun StatusBadge(
    text: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (tone) {
        BadgeTone.Verified -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        BadgeTone.Assessed -> MaterialTheme.skillPilotColors.statusAssessed to MaterialTheme.skillPilotColors.onStatusAssessed
        BadgeTone.Neutral -> MaterialTheme.skillPilotColors.chipNeutral to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (tone == BadgeTone.Verified) FontWeight.Bold else FontWeight.Normal,
            color = textColor,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Preview(name = "StatusBadge Light", showBackground = true)
@Composable
fun StatusBadgeLightPreview() {
    SkillPilotTheme(darkTheme = false) {
        StatusBadge(text = "Verified", tone = BadgeTone.Verified)
    }
}

@Preview(name = "StatusBadge Dark", showBackground = true)
@Composable
fun StatusBadgeDarkPreview() {
    SkillPilotTheme(darkTheme = true) {
        StatusBadge(text = "Assessed", tone = BadgeTone.Assessed)
    }
}
