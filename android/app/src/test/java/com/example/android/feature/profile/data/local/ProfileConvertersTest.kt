package com.example.android.feature.profile.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileConvertersTest {
    private val converters = ProfileConverters()

    @Test
    fun skillsRoundTripPreservesCommasInsideSkillNames() {
        val skills = listOf("C, C++", "Kotlin", "Jetpack Compose")

        assertEquals(skills, converters.toSkills(converters.fromSkills(skills)))
    }

    @Test
    fun emptySkillsRoundTripAsAnEmptyList() {
        assertEquals(emptyList<String>(), converters.toSkills(converters.fromSkills(emptyList())))
    }
}