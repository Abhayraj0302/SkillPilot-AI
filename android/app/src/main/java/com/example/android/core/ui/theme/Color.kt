package com.example.android.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val SkillPilotBackground = Color(0xFFE9ECE3)
val SkillPilotSurface = Color(0xFFF7F9F4)
val SkillPilotPrimary = Color(0xFF191B18)
val SkillPilotAccent = Color(0xFFD2F535)
val SkillPilotTextPrimary = Color(0xFF191B18)
val SkillPilotTextSecondary = Color(0xFF6E7269)
val SkillPilotBorder = Color(0xFFDCE0D5)

// Dark Palette Colors
val SkillPilotDarkBackground = Color(0xFF121411)
val SkillPilotDarkSurface = Color(0xFF1C1F1A)
val SkillPilotDarkSurfaceVariant = Color(0xFF262A24)
val SkillPilotDarkTextPrimary = Color(0xFFEDEFE7)
val SkillPilotDarkTextSecondary = Color(0xFF9EA397)
val SkillPilotDarkBorder = Color(0xFF343831)
val SkillPilotDarkTrack = Color(0xFF2E322B)

@Immutable
data class SkillPilotExtendedColors(
    val progressTrack: Color,
    val chipNeutral: Color,
    val statusAssessed: Color,
    val onStatusAssessed: Color,
    val avatar: Color
)

val LightExtendedColors = SkillPilotExtendedColors(
    progressTrack = Color(0xFFE2E6DC),
    chipNeutral = Color(0xFFE2E6DC),
    statusAssessed = Color(0xFFFEF08A),
    onStatusAssessed = Color(0xFF191B18),
    avatar = Color(0xFFC7CDC1)
)

val DarkExtendedColors = SkillPilotExtendedColors(
    progressTrack = Color(0xFF2E322B),
    chipNeutral = Color(0xFF262A24),
    statusAssessed = Color(0xFFFEF08A),
    onStatusAssessed = Color(0xFF191B18),
    avatar = Color(0xFF343831)
)

val LocalSkillPilotExtendedColors = staticCompositionLocalOf { LightExtendedColors }
