package com.example.android.feature.profile.domain.model

data class ProfilePatch(
    val fields: Map<String, String?> = emptyMap(),
    val skills: Map<String, SkillMutation> = emptyMap()
)

enum class SkillMutation {
    ADD,
    REMOVE
}