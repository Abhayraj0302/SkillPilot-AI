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
    val college: String = PredefinedColleges.list.first(),
    val branch: String = listOf(
        "B.Tech Artificial Intelligence",
        "B.Tech Computer Science",
        "B.Tech Information Technology",
        "B.Tech Electronics & Communication",
        "Other"
    ).first(),
    val semester: String = listOf(
        "Semester 1",
        "Semester 2",
        "Semester 3",
        "Semester 4",
        "Semester 5",
        "Semester 6",
        "Semester 7",
        "Semester 8"
    ).first(),
    val targetRole: String = listOf(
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
    ).first(),
    val customTargetRole: String = "",
    val isLoading: Boolean = false,
    val isPrefilling: Boolean = true,
    val errorMessage: String? = null
)
