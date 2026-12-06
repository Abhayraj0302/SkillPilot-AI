package com.example.android.core.database

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(separator = ",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value.isNullOrEmpty()) return emptyList()
        // TODO: Items containing commas will corrupt the list serialization; a kotlinx.serialization JSON converter should be implemented.
        return value.split(",").map { it.trim() }
    }
}
