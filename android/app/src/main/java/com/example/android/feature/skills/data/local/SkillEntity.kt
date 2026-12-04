package com.example.android.feature.skills.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey
    val id: String = "",
    val name: String = ""
)
