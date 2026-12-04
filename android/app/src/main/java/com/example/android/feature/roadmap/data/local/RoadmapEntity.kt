package com.example.android.feature.roadmap.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roadmaps")
data class RoadmapEntity(
    @PrimaryKey
    val id: String = "",
    val title: String = ""
)
