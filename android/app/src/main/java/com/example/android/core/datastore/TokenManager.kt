package com.example.android.core.datastore

import android.annotation.TargetApi
import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_tokens")

interface TokenManager {
    val cachedAccessToken: String?
    val accessToken: Flow<String?>
    val refreshToken: Flow<String?>
    val userId: Flow<String?>
    val userEmail: Flow<String?>
    val userFullName: Flow<String?>
    suspend fun hydrate() {}
    suspend fun saveTokens(accessToken: String, refreshToken: String)
    suspend fun saveUser(id: String, email: String, fullName: String)
    suspend fun clearTokens()
}

@Singleton
class TokenManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val customDataStore: DataStore<Preferences>? = null,
    private val customAead: Aead? = null
) : TokenManager {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_FULL_NAME_KEY = stringPreferencesKey("user_full_name")
    }

    private val dataStore: DataStore<Preferences>
        get() = customDataStore ?: context.tokenDataStore

    @Volatile
    private var cachedAead: Aead? = null
    private var aeadInitialized = false
    private val aeadLock = Any()

    private suspend fun getOrCreateAead(): Aead? {
        if (aeadInitialized) return cachedAead
        return withContext(Dispatchers.IO) {
            synchronized(aeadLock) {
                if (!aeadInitialized) {
                    cachedAead = customAead ?: try {
                        AeadConfig.register()
                        AndroidKeysetManager.Builder()
                            .withSharedPref(context, "token_keyset", "token_keyset_prefs")
                            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                            .withMasterKeyUri("android-keystore://token_master_key")
                            .build()
                            .keysetHandle
                            .getPrimitive(Aead::class.java)
                    } catch (_: Exception) {
                        null
                    }
                    aeadInitialized = true
                }
                cachedAead
            }
        }
    }

    @Volatile
    override var cachedAccessToken: String? = null
        private set

    @TargetApi(Build.VERSION_CODES.O)
    private fun safeEncodeBase64(bytes: ByteArray): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O || Build.VERSION.SDK_INT == 0) {
            Base64.getEncoder().encodeToString(bytes)
        } else {
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        }
    }

    @TargetApi(Build.VERSION_CODES.O)
    private fun safeDecodeBase64(str: String): ByteArray {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O || Build.VERSION.SDK_INT == 0) {
            Base64.getDecoder().decode(str)
        } else {
            android.util.Base64.decode(str, android.util.Base64.NO_WRAP)
        }
    }

    private fun encrypt(plainText: String, aeadInstance: Aead?): String {
        val aead = aeadInstance ?: return plainText
        return try {
            val encryptedBytes = aead.encrypt(plainText.toByteArray(Charsets.UTF_8), null)
            safeEncodeBase64(encryptedBytes)
        } catch (_: Exception) {
            plainText
        }
    }

    private fun decrypt(cipherTextBase64: String, aeadInstance: Aead?): String? {
        val aead = aeadInstance ?: return cipherTextBase64
        return try {
            val decodedBytes = safeDecodeBase64(cipherTextBase64)
            val decryptedBytes = aead.decrypt(decodedBytes, null)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun hydrate() {
        withContext(Dispatchers.IO) {
            val aeadInstance = getOrCreateAead()
            val preferences = dataStore.data.first()
            val rawAccessToken = preferences[ACCESS_TOKEN_KEY]
            if (rawAccessToken != null) {
                val decrypted = decrypt(rawAccessToken, aeadInstance)
                if (decrypted != null) {
                    cachedAccessToken = decrypted
                } else {
                    clearTokens()
                }
            } else {
                cachedAccessToken = null
            }
        }
    }

    override val accessToken: Flow<String?> = dataStore.data.map { preferences ->
        withContext(Dispatchers.IO) {
            val aeadInstance = getOrCreateAead()
            val rawToken = preferences[ACCESS_TOKEN_KEY]
            if (rawToken != null) {
                val decrypted = decrypt(rawToken, aeadInstance)
                if (decrypted != null) {
                    cachedAccessToken = decrypted
                    decrypted
                } else {
                    cachedAccessToken = null
                    null
                }
            } else {
                cachedAccessToken = null
                null
            }
        }
    }

    override val refreshToken: Flow<String?> = dataStore.data.map { preferences ->
        withContext(Dispatchers.IO) {
            val aeadInstance = getOrCreateAead()
            val rawToken = preferences[REFRESH_TOKEN_KEY]
            if (rawToken != null) {
                decrypt(rawToken, aeadInstance)
            } else {
                null
            }
        }
    }

    override val userId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_ID_KEY]
    }

    override val userEmail: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_EMAIL_KEY]
    }

    override val userFullName: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_FULL_NAME_KEY]
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        withContext(Dispatchers.IO) {
            cachedAccessToken = accessToken
            val aeadInstance = getOrCreateAead()
            val encryptedAccess = encrypt(accessToken, aeadInstance)
            val encryptedRefresh = encrypt(refreshToken, aeadInstance)
            dataStore.edit { preferences ->
                preferences[ACCESS_TOKEN_KEY] = encryptedAccess
                preferences[REFRESH_TOKEN_KEY] = encryptedRefresh
            }
        }
    }

    override suspend fun saveUser(id: String, email: String, fullName: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[USER_ID_KEY] = id
                preferences[USER_EMAIL_KEY] = email
                preferences[USER_FULL_NAME_KEY] = fullName
            }
        }
    }

    override suspend fun clearTokens() {
        withContext(Dispatchers.IO) {
            cachedAccessToken = null
            dataStore.edit { preferences ->
                preferences.remove(ACCESS_TOKEN_KEY)
                preferences.remove(REFRESH_TOKEN_KEY)
                preferences.remove(USER_ID_KEY)
                preferences.remove(USER_EMAIL_KEY)
                preferences.remove(USER_FULL_NAME_KEY)
            }
        }
    }
}
