package com.example.android.feature.resume.domain.usecase

import com.example.android.feature.resume.domain.repository.ResumeRepository
import javax.inject.Inject

class GetResumeUseCase @Inject constructor(
    private val repository: ResumeRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
