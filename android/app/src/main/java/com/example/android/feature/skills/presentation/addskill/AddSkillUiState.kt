package com.example.android.feature.skills.presentation.addskill

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.ui.graphics.vector.ImageVector

data class AddSkillOption(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String
)

data class AddSkillUiState(
    val options: List<AddSkillOption> = listOf(
        AddSkillOption(
            title = "Self-declare",
            description = "Tell us your skill and proficiency.",
            icon = Icons.Outlined.Edit,
            route = "self_declare"
        ),
        AddSkillOption(
            title = "Take assessment",
            description = "Get a score from a short skill check.",
            icon = Icons.Outlined.Check,
            route = "assessment_list"
        ),
        AddSkillOption(
            title = "Attach project",
            description = "Add a repository or project link.",
            icon = Icons.Outlined.Code,
            route = "add_project"
        ),
        AddSkillOption(
            title = "Attach certificate",
            description = "Upload a credential for verification.",
            icon = Icons.Outlined.Description,
            route = "portfolio"
        )
    ),
    val isLoading: Boolean = false
)
