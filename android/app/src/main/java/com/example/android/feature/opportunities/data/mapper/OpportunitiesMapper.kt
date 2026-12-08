package com.example.android.feature.opportunities.data.mapper

import com.example.android.feature.opportunities.data.remote.dto.OpportunityDto
import com.example.android.feature.opportunities.domain.model.Opportunity
import javax.inject.Inject

class OpportunitiesMapper @Inject constructor() {
    fun mapToDomain(dto: OpportunityDto): Opportunity {
        return Opportunity(
            id = dto.id,
            title = dto.title,
            company = dto.company,
            location = dto.location,
            type = dto.type,
            matchPercentage = dto.matchPercentage,
            skills = dto.skills,
            postedDate = dto.postedDate,
            salaryRange = dto.salaryRange
        )
    }
}
