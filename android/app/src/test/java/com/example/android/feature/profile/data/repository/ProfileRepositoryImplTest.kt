package com.example.android.feature.profile.data.repository

import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.profile.data.mapper.ProfileMapper
import com.example.android.feature.profile.data.remote.dto.StudentProfileDto
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileRepositoryImplTest {
    private val mapper = ProfileMapper()

    @Test
    fun profileEntityRoundTripPreservesLocalResumeAndEtagMetadata() {
        val entity = ProfileEntity(
            id = "user-1",
            fullName = "Student",
            email = "student@example.com",
            bio = "Engineer",
            phone = "555-0100",
            linkedinUrl = "https://linkedin.com/in/student",
            githubUrl = "https://github.com/student",
            portfolioUrl = "https://student.dev",
            skills = listOf("Kotlin", "Python"),
            college = "Example University",
            branch = "Computer Science",
            semester = "Semester 4",
            degree = "B.Tech",
            graduationYear = "2027",
            cgpa = "8.8",
            targetRole = "Android Engineer",
            resumeFileName = "resume.pdf",
            resumeUri = "content://resume/1",
            etag = "\"etag-value\"",
            lastPulledAt = 1_767_225_600_000L
        )

        assertEquals(entity, mapper.toEntity(mapper.toDomain(entity)))
    }

    @Test
    fun flatRemoteProfileMapsServerFieldsWithoutResumeMetadata() {
        val profile = mapper.toDomain(
            StudentProfileDto(
                id = "user-1",
                fullName = "Student",
                email = "student@example.com",
                bio = "Engineer",
                skills = listOf("Kotlin"),
                yearOfStudy = "Year 3",
                updatedAt = "2026-12-09T12:00:00Z"
            )
        )

        assertEquals("user-1", profile.id)
        assertEquals("Student", profile.fullName)
        assertEquals("Engineer", profile.bio)
        assertEquals(listOf("Kotlin"), profile.skills)
        assertEquals("Year 3", profile.semester)
        assertEquals(null, profile.resumeUri)
        assertEquals(null, profile.etag)
    }
}