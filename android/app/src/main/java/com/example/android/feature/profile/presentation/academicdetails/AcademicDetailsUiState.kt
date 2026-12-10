package com.example.android.feature.profile.presentation.academicdetails

import com.example.android.feature.onboarding.presentation.profilesetup.PredefinedColleges

data class AcademicDetailsUiState(
    val college: String = "",
    val degree: String = "B.Tech",
    val branch: String = "",
    val semester: String = "Semester 4",
    val graduationYear: String = "2026",
    val collegeOptions: List<String> = PredefinedColleges.list,
    val degreeOptions: List<String> = listOf(
        "B.Tech",
        "B.E.",
        "B.Sc",
        "M.Tech",
        "BCA",
        "MCA",
        "Other"
    ),
    val branchOptions: List<String> = listOf(
        "B.Tech Artificial Intelligence",
        "B.Tech Computer Science",
        "B.Tech Information Technology",
        "B.Tech Electronics & Communication",
        "Other"
    ),
    val semesterOptions: List<String> = listOf(
        "Semester 1",
        "Semester 2",
        "Semester 3",
        "Semester 4",
        "Semester 5",
        "Semester 6",
        "Semester 7",
        "Semester 8"
    ),
    val graduationYearOptions: List<String> = listOf(
        "2024",
        "2025",
        "2026",
        "2027",
        "2028",
        "2029"
    ),
    val isLoading: Boolean = true,
    val hasCachedData: Boolean = false,
    val isStale: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPendingSync: Boolean = false,
    val isSyncFailed: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val refreshErrorMessage: String? = null
)
