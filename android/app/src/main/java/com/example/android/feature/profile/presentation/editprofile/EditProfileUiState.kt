package com.example.android.feature.profile.presentation.editprofile

import com.example.android.feature.onboarding.presentation.profilesetup.PredefinedColleges
import com.example.android.feature.profile.domain.model.StudentProfile

data class EditProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val college: String = "",
    val branch: String = "",
    val semester: String = "",
    val cgpa: String = "",
    val targetRole: String = "",
    val customTargetRole: String = "",
    val collegeOptions: List<String> = PredefinedColleges.list,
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
    val roleOptions: List<String> = listOf(
        "ML Engineer",
        "Data Analyst",
        "Software Engineer",
        "Data Scientist",
        "Frontend Developer",
        "Backend Developer",
        "Full Stack Developer",
        "DevOps Engineer",
        "Android Developer",
        "Cloud Engineer",
        "Product Manager",
        "UI/UX Designer",
        "Cybersecurity Analyst",
        "Other"
    ),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val originalProfile: StudentProfile? = null
)
