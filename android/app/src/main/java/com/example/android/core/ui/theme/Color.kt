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

val SkillPilotBellBackground = Color(0xFFFFFBEB)
val SkillPilotBellIconTint = Color(0xFFD97706)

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

val LocalSkillPilotExtendedColors = staticCompositionLocalOf { LightExtendedColors }
