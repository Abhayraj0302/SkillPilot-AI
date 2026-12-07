package com.example.android.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// TODO: Encrypt tokens using Android Keystore / EncryptedSharedPreferences

private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_tokens")

interface TokenManager {
    val cachedAccessToken: String?
    val accessToken: Flow<String?>
    val refreshToken: Flow<String?>
    val userId: Flow<String?>
    val userEmail: Flow<String?>
    val userFullName: Flow<String?>
    suspend fun saveTokens(accessToken: String, refreshToken: String)
    suspend fun saveUser(id: String, email: String, fullName: String)
    suspend fun clearTokens()
}

@Singleton
class TokenManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : TokenManager {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_FULL_NAME_KEY = stringPreferencesKey("user_full_name")
    }

    @Volatile
    override var cachedAccessToken: String? = null
        private set

    override val accessToken: Flow<String?> = context.tokenDataStore.data.map { preferences ->
        val token = preferences[ACCESS_TOKEN_KEY]
        cachedAccessToken = token
        token
    }

    override val refreshToken: Flow<String?> = context.tokenDataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN_KEY]
    }

    override val userId: Flow<String?> = context.tokenDataStore.data.map { preferences ->
        preferences[USER_ID_KEY]
    }

    override val userEmail: Flow<String?> = context.tokenDataStore.data.map { preferences ->
        preferences[USER_EMAIL_KEY]
    }

    override val userFullName: Flow<String?> = context.tokenDataStore.data.map { preferences ->
        preferences[USER_FULL_NAME_KEY]
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        cachedAccessToken = accessToken
        context.tokenDataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    override suspend fun saveUser(id: String, email: String, fullName: String) {
        context.tokenDataStore.edit { preferences ->
            preferences[USER_ID_KEY] = id
            preferences[USER_EMAIL_KEY] = email
            preferences[USER_FULL_NAME_KEY] = fullName
        }
    }

    override suspend fun clearTokens() {
        cachedAccessToken = null
        context.tokenDataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(USER_EMAIL_KEY)
            preferences.remove(USER_FULL_NAME_KEY)
        }
    }
}
