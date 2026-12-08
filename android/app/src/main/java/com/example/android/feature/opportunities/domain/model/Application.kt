package com.example.android.feature.opportunities.domain.model

data class Application(
    val id: String = "",
    val opportunity: Opportunity = Opportunity(),
    val appliedDate: String = "Just now",
    val status: ApplicationStatus = ApplicationStatus.Applied,
    val statusMessage: String = "Application submitted. Under initial review."
)
