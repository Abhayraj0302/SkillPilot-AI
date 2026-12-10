package com.example.android.feature.profile.domain.model

data class AcademicRecord(
    val college: String = "",
    val degree: String = "B.Tech",
    val branch: String = "",
    val semester: String = "Semester 4",
    val graduationYear: String = "2026",
    val cgpa: String = ""
)

fun AcademicRecord.normalizedForComparison(): AcademicRecord = copy(
    college = college.normalizedAcademicText(),
    degree = degree.normalizedAcademicText().ifBlank { "B.Tech" },
    branch = branch.normalizedAcademicText(),
    semester = normalizeSemester(semester),
    graduationYear = graduationYear.normalizedAcademicText().ifBlank { "2026" },
    cgpa = ""
)

private fun String.normalizedAcademicText(): String = trim().replace(Regex("\\s+"), " ")

private fun normalizeSemester(value: String): String {
    val normalized = value.normalizedAcademicText()
    val semesterMatch = Regex("(?:semester\\s*)?(\\d+)", RegexOption.IGNORE_CASE)
        .matchEntire(normalized)
    val semesterNumber = semesterMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
    if (semesterNumber != null) {
        return if (semesterNumber in 1..8) "Semester $semesterNumber" else "Semester 4"
    }
    if (normalized.startsWith("semester", ignoreCase = true)) return "Semester 4"
    return normalized.ifBlank { "Semester 4" }
}
