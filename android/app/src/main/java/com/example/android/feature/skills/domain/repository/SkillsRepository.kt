package com.example.android.feature.skills.domain.repository

import com.example.android.feature.skills.domain.model.EvidenceItem
import com.example.android.feature.skills.domain.model.Skill
import com.example.android.feature.skills.domain.model.SkillClaim

interface SkillsRepository {
    suspend fun getSkills(): List<Skill>
    suspend fun addSkillClaim(claim: SkillClaim)
    suspend fun getSkillEvidence(skillId: String): List<EvidenceItem>
}
