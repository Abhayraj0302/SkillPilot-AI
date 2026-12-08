package com.example.android.feature.opportunities.domain.model

data class Opportunity(
    val id: String = "",
    val title: String = "",
    val company: String = "",
    val location: String = "",
    val type: String = "",
    val matchPercentage: Int = 0,
    val skills: List<String> = emptyList(),
    val postedDate: String = "",
    val salaryRange: String = "",
    val description: String = "",
    val experienceLevel: String = "",
    val department: String = "",
    val isBookmarked: Boolean = false,
    val isApplied: Boolean = false
)
