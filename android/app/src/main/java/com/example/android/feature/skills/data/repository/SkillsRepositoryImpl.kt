package com.example.android.feature.skills.data.repository

import com.example.android.feature.skills.data.local.SkillDao
import com.example.android.feature.skills.data.remote.SkillsApi
import com.example.android.feature.skills.domain.model.EvidenceItem
import com.example.android.feature.skills.domain.model.Skill
import com.example.android.feature.skills.domain.model.SkillClaim
import com.example.android.feature.skills.domain.repository.SkillsRepository
import javax.inject.Inject

class SkillsRepositoryImpl @Inject constructor(
    private val api: SkillsApi,
    private val dao: SkillDao
) : SkillsRepository {
    override suspend fun getSkills(): List<Skill> = emptyList()
    override suspend fun addSkillClaim(claim: SkillClaim) {}
    override suspend fun getSkillEvidence(skillId: String): List<EvidenceItem> = emptyList()
}
