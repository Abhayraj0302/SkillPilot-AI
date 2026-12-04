package com.example.android.core.di

import com.example.android.feature.assessment.data.repository.AssessmentRepositoryImpl
import com.example.android.feature.assessment.domain.repository.AssessmentRepository
import com.example.android.feature.assistant.data.repository.AssistantRepositoryImpl
import com.example.android.feature.assistant.domain.repository.AssistantRepository
import com.example.android.feature.auth.data.repository.AuthRepositoryImpl
import com.example.android.feature.auth.domain.repository.AuthRepository
import com.example.android.feature.careergoal.data.repository.CareerGoalRepositoryImpl
import com.example.android.feature.careergoal.domain.repository.CareerGoalRepository
import com.example.android.feature.dashboard.data.repository.DashboardRepositoryImpl
import com.example.android.feature.dashboard.domain.repository.DashboardRepository
import com.example.android.feature.learning.data.repository.LearningRepositoryImpl
import com.example.android.feature.learning.domain.repository.LearningRepository
import com.example.android.feature.notifications.data.repository.NotificationsRepositoryImpl
import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import com.example.android.feature.onboarding.data.repository.OnboardingRepositoryImpl
import com.example.android.feature.onboarding.domain.repository.OnboardingRepository
import com.example.android.feature.opportunities.data.repository.OpportunitiesRepositoryImpl
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import com.example.android.feature.portfolio.data.repository.PortfolioRepositoryImpl
import com.example.android.feature.portfolio.domain.repository.PortfolioRepository
import com.example.android.feature.profile.data.repository.ProfileRepositoryImpl
import com.example.android.feature.profile.domain.repository.ProfileRepository
import com.example.android.feature.resume.data.repository.ResumeRepositoryImpl
import com.example.android.feature.resume.domain.repository.ResumeRepository
import com.example.android.feature.roadmap.data.repository.RoadmapRepositoryImpl
import com.example.android.feature.roadmap.domain.repository.RoadmapRepository
import com.example.android.feature.settings.data.repository.SettingsRepositoryImpl
import com.example.android.feature.settings.domain.repository.SettingsRepository
import com.example.android.feature.skillgap.data.repository.SkillGapRepositoryImpl
import com.example.android.feature.skillgap.domain.repository.SkillGapRepository
import com.example.android.feature.skills.data.repository.SkillsRepositoryImpl
import com.example.android.feature.skills.domain.repository.SkillsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindOnboardingRepository(impl: OnboardingRepositoryImpl): OnboardingRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindSkillsRepository(impl: SkillsRepositoryImpl): SkillsRepository

    @Binds
    @Singleton
    abstract fun bindAssessmentRepository(impl: AssessmentRepositoryImpl): AssessmentRepository

    @Binds
    @Singleton
    abstract fun bindResumeRepository(impl: ResumeRepositoryImpl): ResumeRepository

    @Binds
    @Singleton
    abstract fun bindCareerGoalRepository(impl: CareerGoalRepositoryImpl): CareerGoalRepository

    @Binds
    @Singleton
    abstract fun bindSkillGapRepository(impl: SkillGapRepositoryImpl): SkillGapRepository

    @Binds
    @Singleton
    abstract fun bindRoadmapRepository(impl: RoadmapRepositoryImpl): RoadmapRepository

    @Binds
    @Singleton
    abstract fun bindLearningRepository(impl: LearningRepositoryImpl): LearningRepository

    @Binds
    @Singleton
    abstract fun bindOpportunitiesRepository(impl: OpportunitiesRepositoryImpl): OpportunitiesRepository

    @Binds
    @Singleton
    abstract fun bindPortfolioRepository(impl: PortfolioRepositoryImpl): PortfolioRepository

    @Binds
    @Singleton
    abstract fun bindAssistantRepository(impl: AssistantRepositoryImpl): AssistantRepository

    @Binds
    @Singleton
    abstract fun bindNotificationsRepository(impl: NotificationsRepositoryImpl): NotificationsRepository

    @Binds
    @Singleton
    abstract fun bindDashboardRepository(impl: DashboardRepositoryImpl): DashboardRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
