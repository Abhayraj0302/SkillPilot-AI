package com.example.android.feature.profile.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

class ProfileConverters {
    private val skillsSerializer = ListSerializer(String.serializer())

    @TypeConverter
    fun fromSkills(skills: List<String>): String = Json.encodeToString(skillsSerializer, skills)

    @TypeConverter
    fun toSkills(value: String): List<String> =
        runCatching { Json.decodeFromString(skillsSerializer, value) }.getOrDefault(emptyList())
}