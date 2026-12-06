package com.example.android.feature.onboarding.presentation.profilesetup

object PredefinedColleges {
    val list = listOf(
        "Sahyadri Institute of Technology",
        "IIT Bombay (Indian Institute of Technology)",
        "IIT Delhi (Indian Institute of Technology)",
        "IIT Madras (Indian Institute of Technology)",
        "NIT Surathkal (National Institute of Technology)",
        "NIT Trichy (National Institute of Technology)",
        "BITS Pilani",
        "VIT Vellore (Vellore Institute of Technology)",
        "Manipal Institute of Technology (MIT)",
        "PES University, Bengaluru",
        "RV College of Engineering (RVCE), Bengaluru",
        "BMS College of Engineering (BMSCE)",
        "Ramaiah Institute of Technology (MSRIT)",
        "Delhi Technological University (DTU)",
        "Anna University, Chennai",
        "VTU (Visvesvaraya Technological University)",
        "SRM Institute of Science and Technology",
        "COEP Technological University, Pune",
        "Thapar Institute of Engineering & Technology",
        "Amity University",
        "Other"
    )
}

data class ProfileSetupUiState(
    val fullName: String = "",
    val college: String = "Sahyadri Institute of Technology",
    val branch: String = "B.Tech Artificial Intelligence",
    val yearOfStudy: String = "1st year",
    val targetRole: String = "ML Engineer",
    val customTargetRole: String = "",
    val collegeOptions: List<String> = PredefinedColleges.list,
    val branchOptions: List<String> = listOf(
        "B.Tech Artificial Intelligence",
        "B.Tech Computer Science",
        "B.Tech Information Technology",
        "B.Tech Electronics & Communication",
        "Other"
    ),
    val yearOptions: List<String> = listOf(
        "1st year",
        "2nd year",
        "3rd year",
        "4th year",
        "Postgraduate"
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
    val errorMessage: String? = null
)
