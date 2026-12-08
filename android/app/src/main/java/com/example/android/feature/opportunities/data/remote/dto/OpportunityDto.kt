package com.example.android.feature.opportunities.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class OpportunityDto(
    val id: String = "",
    val title: String = "",
    val company: String = "",
    val location: String = "",
    val type: String = "",
    val matchPercentage: Int = 0,
    val skills: List<String> = emptyList(),
    val postedDate: String = "",
    val salaryRange: String = ""
)
