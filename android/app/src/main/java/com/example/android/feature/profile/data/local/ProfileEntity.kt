package com.example.android.feature.profile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
// Expanded database schema to store comprehensive student profile and academic details
data class ProfileEntity(
    @PrimaryKey
    val id: String = "1",
    val fullName: String = "",
    val email: String = "",
    val college: String = "",
    val branch: String = "",
    val yearOfStudy: String = "",
    val cgpa: String = "",
    val targetRole: String = "",
    val resumeFileName: String = "",
    val resumeUploadedDate: String = "",
    val isResumeVerified: Boolean = false,
    val resumeUri: String? = null
)
