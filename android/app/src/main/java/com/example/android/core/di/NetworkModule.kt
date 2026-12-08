package com.example.android.core.di

import android.util.Log
import com.example.android.BuildConfig
import com.example.android.core.network.AuthInterceptor
import com.example.android.core.network.TokenAuthenticator
import com.example.android.feature.assessment.data.remote.AssessmentApi
import com.example.android.feature.assistant.data.remote.AssistantApi
import com.example.android.feature.auth.data.remote.AuthApi
import com.example.android.feature.careergoal.data.remote.CareerGoalApi
import com.example.android.feature.dashboard.data.remote.DashboardApi
import com.example.android.feature.learning.data.remote.LearningApi
import com.example.android.feature.notifications.data.remote.NotificationsApi
import com.example.android.feature.onboarding.data.remote.OnboardingApi
import com.example.android.feature.opportunities.data.remote.OpportunitiesApi
import com.example.android.feature.portfolio.data.remote.PortfolioApi
import com.example.android.feature.profile.data.remote.ProfileApi
import com.example.android.feature.resume.data.remote.ResumeApi
import com.example.android.feature.roadmap.data.remote.RoadmapApi
import com.example.android.feature.settings.data.remote.SettingsApi
import com.example.android.feature.skillgap.data.remote.SkillGapApi
import com.example.android.feature.skills.data.remote.SkillsApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        if (BuildConfig.DEBUG) {
            Log.d("NetworkModule", "API Base URL: ${BuildConfig.API_BASE_URL}")
        }
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideOnboardingApi(retrofit: Retrofit): OnboardingApi = retrofit.create(OnboardingApi::class.java)

    @Provides
    @Singleton
    fun provideProfileApi(retrofit: Retrofit): ProfileApi = retrofit.create(ProfileApi::class.java)

    @Provides
    @Singleton
    fun provideSkillsApi(retrofit: Retrofit): SkillsApi = retrofit.create(SkillsApi::class.java)

    @Provides
    @Singleton
    fun provideAssessmentApi(retrofit: Retrofit): AssessmentApi = retrofit.create(AssessmentApi::class.java)

    @Provides
    @Singleton
    fun provideResumeApi(retrofit: Retrofit): ResumeApi = retrofit.create(ResumeApi::class.java)

    @Provides
    @Singleton
    fun provideCareerGoalApi(retrofit: Retrofit): CareerGoalApi = retrofit.create(CareerGoalApi::class.java)

    @Provides
    @Singleton
    fun provideSkillGapApi(retrofit: Retrofit): SkillGapApi = retrofit.create(SkillGapApi::class.java)

    @Provides
    @Singleton
    fun provideRoadmapApi(retrofit: Retrofit): RoadmapApi = retrofit.create(RoadmapApi::class.java)

    @Provides
    @Singleton
    fun provideLearningApi(retrofit: Retrofit): LearningApi = retrofit.create(LearningApi::class.java)

    @Provides
    @Singleton
    fun provideOpportunitiesApi(retrofit: Retrofit): OpportunitiesApi = retrofit.create(OpportunitiesApi::class.java)

    @Provides
    @Singleton
    fun providePortfolioApi(retrofit: Retrofit): PortfolioApi = retrofit.create(PortfolioApi::class.java)

    @Provides
    @Singleton
    fun provideAssistantApi(retrofit: Retrofit): AssistantApi = retrofit.create(AssistantApi::class.java)

    @Provides
    @Singleton
    fun provideNotificationsApi(retrofit: Retrofit): NotificationsApi = retrofit.create(NotificationsApi::class.java)

    @Provides
    @Singleton
    fun provideDashboardApi(retrofit: Retrofit): DashboardApi = retrofit.create(DashboardApi::class.java)

    @Provides
    @Singleton
    fun provideSettingsApi(retrofit: Retrofit): SettingsApi = retrofit.create(SettingsApi::class.java)
}
