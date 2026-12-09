package com.example.android.feature.profile.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "profiles")
@TypeConverters(ProfileConverters::class)
data class ProfileEntity(
    @PrimaryKey
    val id: String = "1",
    val fullName: String = "",
    val email: String = "",
    val bio: String = "",
    val phone: String = "",
    val linkedinUrl: String = "",
    val githubUrl: String = "",
    val portfolioUrl: String = "",
    val skills: List<String> = emptyList(),
    val college: String = "",
    val branch: String = "",
    @ColumnInfo(name = "yearOfStudy") val semester: String = "",
    val cgpa: String = "",
    val targetRole: String = "",
    val resumeFileName: String = "",
    val resumeUploadedDate: String = "",
    val isResumeVerified: Boolean = false,
    val resumeUri: String? = null
)
