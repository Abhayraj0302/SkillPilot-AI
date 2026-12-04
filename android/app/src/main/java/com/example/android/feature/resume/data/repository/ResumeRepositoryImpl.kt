package com.example.android.feature.resume.data.repository

import com.example.android.feature.resume.data.remote.ResumeApi
import com.example.android.feature.resume.domain.model.ParsedResume
import com.example.android.feature.resume.domain.model.Resume
import com.example.android.feature.resume.domain.repository.ResumeRepository
import javax.inject.Inject

class ResumeRepositoryImpl @Inject constructor(
    private val api: ResumeApi
) : ResumeRepository {
    override suspend fun uploadResume() {}
    override suspend fun getResume(): Resume = Resume()
    override suspend fun updateParsedResume(parsedResume: ParsedResume) {}
    override suspend fun deleteResume() {}
}
