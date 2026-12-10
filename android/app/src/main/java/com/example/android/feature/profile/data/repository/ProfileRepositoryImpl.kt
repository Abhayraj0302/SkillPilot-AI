package com.example.android.feature.profile.data.repository

import androidx.room.withTransaction
import com.example.android.core.database.AppDatabase
import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.ApiException
import com.example.android.core.network.unwrapOrThrow
import com.example.android.core.sync.SyncScheduler
import com.example.android.feature.profile.data.local.PendingChangeDao
import com.example.android.feature.profile.data.local.PendingChangeEntity
import com.example.android.feature.profile.data.local.PendingChangeEntityType
import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.profile.data.mapper.ProfileMapper
import com.example.android.feature.profile.data.remote.ProfileApi
import com.example.android.feature.profile.data.remote.dto.ProfileSkillsPatchDto
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import com.example.android.feature.profile.domain.model.CacheFreshness
import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.ProfileSnapshot
import com.example.android.feature.profile.domain.model.ProfileSyncStatus
import com.example.android.feature.profile.domain.model.SkillMutation
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import com.example.android.feature.profile.domain.repository.ProfileSaveResult
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val api: ProfileApi,
    private val database: AppDatabase,
    private val profileDao: ProfileDao,
    private val pendingChangeDao: PendingChangeDao,
    private val tokenManager: TokenManager,
    private val mapper: ProfileMapper,
    private val syncScheduler: SyncScheduler
) : ProfileRepository {
    private val refreshMutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override fun observeProfile(): Flow<StudentProfile?> = accountScopedProfileFlow { accountId ->
        profileDao.getProfile(accountId).map { entity -> entity?.let(mapper::toDomain) }
    }

    override fun observeProfileSnapshot(): Flow<ProfileSnapshot?> = accountScopedProfileFlow { accountId ->
        combine(
            profileDao.getProfile(accountId),
            pendingChangeDao.observeForEntity(accountId, PendingChangeEntityType.PROFILE, accountId)
        ) { profile, changes -> profile?.toSnapshot(changes) }
    }

    private fun <T : Any> accountScopedProfileFlow(query: (String) -> Flow<T?>): Flow<T?> = flow {
        var previousAccountId: String? = null
        emitAll(
            tokenManager.userId.transformLatest { userId ->
                val accountId = userId?.takeIf(String::isNotBlank)
                if (previousAccountId != null && previousAccountId != accountId) emit(null)
                previousAccountId = accountId
                if (accountId == null) emit(null) else emitAll(query(accountId))
            }
        )
    }

    override suspend fun getProfile(): StudentProfile {
        val accountId = currentAccountId()
        profileDao.getProfileEntity(accountId)?.let { return mapper.toDomain(it) }
        refreshProfile(force = true)
        return profileDao.getProfileEntity(accountId)?.let(mapper::toDomain)
            ?: throw IllegalStateException("Profile is unavailable for the authenticated account")
    }

    override suspend fun refreshProfile(force: Boolean) {
        refreshMutex.withLock {
            val accountId = currentAccountId()
            val cached = profileDao.getProfileEntity(accountId)
            val now = System.currentTimeMillis()
            if (!force && cached?.lastPulledAt?.let { now >= it && now - it < PROFILE_CACHE_TTL_MILLIS } == true) return

            val accessToken = accessTokenFor(accountId) ?: return
            val response = api.getProfile(
                ifNoneMatch = cached?.etag,
                expectedAccountId = accountId,
                authorization = "Bearer $accessToken"
            )
            val responseEtag = response.headers()[ETAG_HEADER] ?: cached?.etag
            if (response.code() == NOT_MODIFIED_STATUS) {
                database.withTransaction {
                    if (profileDao.getProfileEntity(accountId) != null) {
                        profileDao.updateLastPulledAt(accountId, System.currentTimeMillis(), responseEtag)
                    }
                }
                return
            }

            val remoteProfile = mapper.toDomain(response.unwrapOrThrow())
            check(remoteProfile.id == accountId) { "Profile response does not match the authenticated account" }
            applyRemoteProfile(accountId, remoteProfile, responseEtag)
        }
    }

    override suspend fun updateProfile(patch: ProfilePatch): ProfileSaveResult {
        val accountId = currentAccountId()
        if (profileDao.getProfileEntity(accountId) == null) getProfile()

        var changed = false
        database.withTransaction {
            val entity = profileDao.getProfileEntity(accountId)
                ?: throw IllegalStateException("Profile is unavailable for the authenticated account")
            var profile = mapper.toDomain(entity)

            patch.fields.forEach { (field, requestedValue) ->
                val value = requestedValue?.trim()
                val currentValue = profile.fieldValue(field)
                if (currentValue == value) return@forEach
                profile = profile.withFieldValue(field, value)
                changed = true
                if (field !in LOCAL_ONLY_FIELDS) {
                    require(field in PROFILE_FIELDS) { "Unsupported profile field: $field" }
                    pendingChangeDao.upsert(
                        PendingChangeEntity(
                            accountId = accountId,
                            entityType = PendingChangeEntityType.PROFILE,
                            entityId = accountId,
                            field = field,
                            valueJson = json.encodeToString(JsonElement.serializer(), value.toJsonElement(field)),
                            changeId = UUID.randomUUID().toString(),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            }

            patch.skills.forEach { (skill, mutation) ->
                require(skill.isNotBlank() && skill.length <= MAX_SKILL_LENGTH) {
                    "Profile skills must contain 1 to $MAX_SKILL_LENGTH characters"
                }
                val alreadyPresent = skill in profile.skills
                val shouldBePresent = mutation == SkillMutation.ADD
                if (alreadyPresent == shouldBePresent) return@forEach
                val updatedSkills = if (shouldBePresent) profile.skills + skill else profile.skills - skill
                require(updatedSkills.size <= MAX_SKILLS) { "A profile cannot contain more than $MAX_SKILLS skills" }
                profile = profile.copy(skills = updatedSkills)
                pendingChangeDao.upsert(
                    PendingChangeEntity(
                        accountId = accountId,
                        entityType = PendingChangeEntityType.PROFILE,
                        entityId = accountId,
                        field = "$SKILL_FIELD_PREFIX$skill",
                        valueJson = json.encodeToString(
                            JsonElement.serializer(),
                            JsonPrimitive(mutation.toWireValue())
                        ),
                        changeId = UUID.randomUUID().toString(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                changed = true
            }

            if (changed) profileDao.insertProfile(mapper.toEntity(profile))
        }

        if (!changed) return ProfileSaveResult.UNCHANGED
        if (pendingChangeDao.hasReady(accountId)) syncScheduler.enqueue(accountId)
        return ProfileSaveResult.SAVED
    }

    override suspend fun synchronizePendingChanges(accountId: String): Boolean {
        if (currentAccountIdOrNull() != accountId) return false

        for (change in pendingChangeDao.getReady(accountId)) {
            if (currentAccountIdOrNull() != accountId) return false
            val accessToken = accessTokenFor(accountId) ?: return false
            try {
                val response = api.updateProfile(
                    request = change.toRequest(),
                    expectedAccountId = accountId,
                    authorization = "Bearer $accessToken"
                )
                val responseEtag = response.headers()[ETAG_HEADER]
                val remoteProfile = mapper.toDomain(response.unwrapOrThrow())
                check(remoteProfile.id == accountId) { "Profile response does not match the queued account" }
                if (currentAccountIdOrNull() != accountId) return false
                acknowledgeChange(change, remoteProfile, responseEtag)
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                if (error.httpStatus == 401 || error.httpStatus == 408 || error.httpStatus == 429 || error.httpStatus >= 500) {
                    return true
                }
                pendingChangeDao.setError(
                    accountId = change.accountId,
                    entityType = change.entityType,
                    entityId = change.entityId,
                    field = change.field,
                    changeId = change.changeId,
                    error = error.fieldErrors.entries.firstOrNull { (field, _) -> field.endsWith(change.field) }?.value
                        ?: error.message
                )
            } catch (_: IOException) {
                return true
            }
        }
        return false
    }

    override suspend fun retryFailedProfileSync() {
        val accountId = currentAccountId()
        pendingChangeDao.clearErrors(accountId)
        if (pendingChangeDao.hasReady(accountId)) syncScheduler.enqueue(accountId)
    }

    override suspend fun deleteAccountData(accountId: String) {
        database.withTransaction {
            pendingChangeDao.deleteForAccount(accountId)
            profileDao.deleteProfile(accountId)
        }
        syncScheduler.cancel(accountId)
    }

    private suspend fun applyRemoteProfile(
        accountId: String,
        remoteProfile: StudentProfile,
        responseEtag: String?
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val latestEntity = profileDao.getProfileEntity(accountId)
            val pending = pendingChangeDao.getForEntity(accountId, PendingChangeEntityType.PROFILE, accountId)
            var merged = remoteProfile.copy(
                resumeFileName = latestEntity?.resumeFileName.orEmpty(),
                resumeUri = latestEntity?.resumeUri,
                etag = responseEtag ?: latestEntity?.etag,
                lastPulledAt = now
            )
            pending.forEach { merged = merged.apply(it) }
            profileDao.insertProfile(mapper.toEntity(merged))
        }
    }

    private suspend fun acknowledgeChange(
        change: PendingChangeEntity,
        remoteProfile: StudentProfile,
        responseEtag: String?
    ) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            pendingChangeDao.deleteIfChangeIdMatches(
                accountId = change.accountId,
                entityType = change.entityType,
                entityId = change.entityId,
                field = change.field,
                changeId = change.changeId
            )
            val latestEntity = profileDao.getProfileEntity(change.accountId)
            val pending = pendingChangeDao.getForEntity(
                change.accountId,
                PendingChangeEntityType.PROFILE,
                change.accountId
            )
            var merged = remoteProfile.copy(
                resumeFileName = latestEntity?.resumeFileName.orEmpty(),
                resumeUri = latestEntity?.resumeUri,
                etag = responseEtag ?: latestEntity?.etag,
                lastPulledAt = now
            )
            pending.forEach { merged = merged.apply(it) }
            profileDao.insertProfile(mapper.toEntity(merged))
        }
    }

    private suspend fun currentAccountId(): String = currentAccountIdOrNull()
        ?: throw IllegalStateException("No authenticated account is available")

    private suspend fun currentAccountIdOrNull(): String? =
        tokenManager.userId.firstOrNull()?.takeIf(String::isNotBlank)

    private suspend fun accessTokenFor(accountId: String): String? {
        if (currentAccountIdOrNull() != accountId) return null
        return tokenManager.accessToken.firstOrNull()?.takeIf(String::isNotBlank)
    }

    private fun ProfileEntity.toSnapshot(changes: List<PendingChangeEntity>): ProfileSnapshot {
        val now = System.currentTimeMillis()
        val syncStatus = when {
            changes.isEmpty() -> ProfileSyncStatus.SYNCED
            changes.any { it.error != null } -> ProfileSyncStatus.FAILED
            else -> ProfileSyncStatus.PENDING
        }
        val isFresh = lastPulledAt?.let { now >= it && now - it < PROFILE_CACHE_TTL_MILLIS } == true
        return ProfileSnapshot(
            profile = mapper.toDomain(this),
            freshness = if (isFresh) CacheFreshness.FRESH else CacheFreshness.STALE,
            lastPulledAt = lastPulledAt,
            syncStatus = syncStatus
        )
    }

    private fun StudentProfile.fieldValue(field: String): String? = when (field) {
        "fullName" -> fullName
        "bio" -> bio
        "phone" -> phone
        "linkedinUrl" -> linkedinUrl
        "githubUrl" -> githubUrl
        "portfolioUrl" -> portfolioUrl
        "college" -> college
        "branch" -> branch
        "yearOfStudy" -> semester
        "degree" -> degree
        "graduationYear" -> graduationYear
        "cgpa" -> cgpa
        "targetRole" -> targetRole
        "resumeFileName" -> resumeFileName
        "resumeUri" -> resumeUri
        else -> throw IllegalArgumentException("Unsupported profile field: $field")
    }

    private fun StudentProfile.withFieldValue(field: String, value: String?): StudentProfile = when (field) {
        "fullName" -> copy(fullName = value.orEmpty())
        "bio" -> copy(bio = value.orEmpty())
        "phone" -> copy(phone = value.orEmpty())
        "linkedinUrl" -> copy(linkedinUrl = value.orEmpty())
        "githubUrl" -> copy(githubUrl = value.orEmpty())
        "portfolioUrl" -> copy(portfolioUrl = value.orEmpty())
        "college" -> copy(college = value.orEmpty())
        "branch" -> copy(branch = value.orEmpty())
        "yearOfStudy" -> copy(semester = value.orEmpty())
        "degree" -> copy(degree = value.orEmpty())
        "graduationYear" -> copy(graduationYear = value.orEmpty())
        "cgpa" -> copy(cgpa = value.orEmpty())
        "targetRole" -> copy(targetRole = value.orEmpty())
        "resumeFileName" -> copy(resumeFileName = value.orEmpty())
        "resumeUri" -> copy(resumeUri = value)
        else -> throw IllegalArgumentException("Unsupported profile field: $field")
    }

    private fun StudentProfile.apply(change: PendingChangeEntity): StudentProfile {
        if (change.field.startsWith(SKILL_FIELD_PREFIX)) {
            val skill = change.field.removePrefix(SKILL_FIELD_PREFIX)
            return when (json.decodeFromString<String>(change.valueJson)) {
                SkillMutation.ADD.toWireValue() -> copy(skills = (skills + skill).distinct())
                else -> copy(skills = skills - skill)
            }
        }
        val value = json.decodeFromString<JsonElement>(change.valueJson)
            .takeUnless { it is JsonNull }
            ?.jsonPrimitive
            ?.contentOrNull
        return withFieldValue(change.field, value)
    }

    private fun PendingChangeEntity.toRequest(): ProfileUpdateRequestDto {
        if (field.startsWith(SKILL_FIELD_PREFIX)) {
            val skill = field.removePrefix(SKILL_FIELD_PREFIX)
            val mutation = json.decodeFromString<String>(valueJson)
            return ProfileUpdateRequestDto(
                set = emptyMap(),
                skills = ProfileSkillsPatchDto(
                    add = if (mutation == SkillMutation.ADD.toWireValue()) listOf(skill) else emptyList(),
                    remove = if (mutation == SkillMutation.REMOVE.toWireValue()) listOf(skill) else emptyList()
                )
            )
        }
        return ProfileUpdateRequestDto(
            set = mapOf(field to json.decodeFromString(valueJson))
        )
    }

    private fun String?.toJsonElement(field: String): JsonElement =
        if (this == null || (isEmpty() && field != "fullName")) JsonNull else JsonPrimitive(this)

    private fun SkillMutation.toWireValue(): String = when (this) {
        SkillMutation.ADD -> "add"
        SkillMutation.REMOVE -> "remove"
    }

    private companion object {
        const val SKILL_FIELD_PREFIX = "skill:"
        const val ETAG_HEADER = "ETag"
        const val NOT_MODIFIED_STATUS = 304
        const val PROFILE_CACHE_TTL_MILLIS = 5 * 60 * 1000L
        const val MAX_SKILLS = 50
        const val MAX_SKILL_LENGTH = 100
        val LOCAL_ONLY_FIELDS = setOf("resumeFileName", "resumeUri")
        val PROFILE_FIELDS = setOf(
            "fullName",
            "bio",
            "phone",
            "linkedinUrl",
            "githubUrl",
            "portfolioUrl",
            "college",
            "branch",
            "yearOfStudy",
            "degree",
            "graduationYear",
            "cgpa",
            "targetRole"
        )
    }
}