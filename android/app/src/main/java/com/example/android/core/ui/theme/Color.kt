package com.example.android.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val SkillPilotBackground = Color(0xFFE9ECE3)
val SkillPilotSurface = Color(0xFFF7F9F4)
val SkillPilotPrimary = Color(0xFF191B18)
val SkillPilotAccent = Color(0xFFD2F535)
val SkillPilotDarkAccent = Color(0xFF466600)
val SkillPilotTextPrimary = Color(0xFF191B18)
val SkillPilotTextSecondary = Color(0xFF5B5F56)
val SkillPilotBorder = Color(0xFFDCE0D5)

val SkillPilotBellBackground = Color(0xFFFFFBEB)
val SkillPilotBellIconTint = Color(0xFF92400E)

val UnreadNotificationBackground = Color(0xFFFFFDF5)
val NotifOpportunityIconTint = Color(0xFF0369A1)
val NotifOpportunityIconBg = Color(0xFFE0F2FE)
val NotifSkillIconTint = Color(0xFF15803D)
val NotifSkillIconBg = Color(0xFFDCFCE7)
val NotifAssessmentIconTint = Color(0xFF6B21A8)
val NotifAssessmentIconBg = Color(0xFFF3E8FF)
val NotifRoadmapIconTint = Color(0xFFB45309)
val NotifRoadmapIconBg = Color(0xFFFEF3C7)
val NotifLearningIconTint = Color(0xFF1D4ED8)
val NotifLearningIconBg = Color(0xFFDBEAFE)
val NotifSystemIconTint = Color(0xFF334155)
val NotifSystemIconBg = Color(0xFFF1F5F9)

val ResumeTextHeader = Color(0xFF1E1E1E)
val ResumeTextBody = Color(0xFF555555)
val ResumeTextSub = Color(0xFF222222)
val ResumeTextMuted = Color(0xFF666666)
val ResumePageBadgeBg = Color(0xFFF0F0F0)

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
