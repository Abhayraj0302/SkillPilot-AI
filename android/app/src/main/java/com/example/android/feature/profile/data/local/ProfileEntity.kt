package com.example.android.feature.profile.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "profiles")
@TypeConverters(ProfileConverters::class)
data class ProfileEntity(
    @PrimaryKey
    val id: String = "",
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
    val degree: String = "",
    val graduationYear: String = "",
    val cgpa: String = "",
    val targetRole: String = "",
    val resumeFileName: String = "",
    val resumeUri: String? = null,
    val etag: String? = null,
    val lastPulledAt: Long? = null
)
