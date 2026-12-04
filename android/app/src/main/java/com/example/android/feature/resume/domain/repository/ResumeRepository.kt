package com.example.android.feature.resume.domain.repository

import com.example.android.feature.resume.domain.model.ParsedResume
import com.example.android.feature.resume.domain.model.Resume

interface ResumeRepository {
    suspend fun uploadResume()
    suspend fun getResume(): Resume
    suspend fun updateParsedResume(parsedResume: ParsedResume)
    suspend fun deleteResume()
}
