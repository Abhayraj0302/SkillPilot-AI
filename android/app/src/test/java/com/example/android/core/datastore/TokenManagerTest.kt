package com.example.android.core.datastore

import android.content.Context
import android.content.ContextWrapper
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.security.GeneralSecurityException
import java.util.Base64

@OptIn(ExperimentalCoroutinesApi::class)
class TokenManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dummyContext: Context = object : ContextWrapper(null) {}
    private lateinit var validAead: Aead

    @Before
    fun setUp() {
        AeadConfig.register()
        @Suppress("DEPRECATION")
        validAead = KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(Aead::class.java)
    }

    private fun CoroutineScope.createDataStore(fileName: String = "test_tokens.preferences_pb"): DataStore<Preferences> {
        val file = tempFolder.newFile(fileName)
        return PreferenceDataStoreFactory.create(
            scope = this,
            produceFile = { file }
        )
    }

    @Test
    fun testSaveTokensAndRetrieveFlows() = runTest {
        val dataStore = backgroundScope.createDataStore()
        val tokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )

        tokenManager.saveTokens("access_123", "refresh_456")

        assertEquals("access_123", tokenManager.cachedAccessToken)
        assertEquals("access_123", tokenManager.accessToken.first())
        assertEquals("refresh_456", tokenManager.refreshToken.first())
    }

    @Test
    fun testTokensStoredWithJavaBase64RemainReadable() = runTest {
        val dataStore = backgroundScope.createDataStore("legacy_base64.preferences_pb")
        fun legacyEncrypt(value: String): String =
            Base64.getEncoder().encodeToString(validAead.encrypt(value.toByteArray(Charsets.UTF_8), null))
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey("access_token")] = legacyEncrypt("legacy_access")
            preferences[stringPreferencesKey("refresh_token")] = legacyEncrypt("legacy_refresh")
        }
        val tokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )

        tokenManager.hydrate()

        assertEquals("legacy_access", tokenManager.cachedAccessToken)
        assertEquals("legacy_refresh", tokenManager.refreshToken.first())
        tokenManager.saveTokens("new_access", "new_refresh")
        val stored = dataStore.data.first()[stringPreferencesKey("access_token")]!!
        assertEquals("new_access", String(validAead.decrypt(Base64.getDecoder().decode(stored), null), Charsets.UTF_8))
    }

    @Test
    fun testHydrateExplicitlyPopulatesCachedAccessToken() = runTest {
        val dataStore = backgroundScope.createDataStore("hydrate_tokens.preferences_pb")
        val tokenManager1 = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )

        tokenManager1.saveTokens("hydrated_access_token", "refresh_token")

        val tokenManager2 = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )
        assertNull(tokenManager2.cachedAccessToken)

        tokenManager2.hydrate()
        assertEquals("hydrated_access_token", tokenManager2.cachedAccessToken)
    }

    @Test
    fun testDecryptFailureOnHydrateClearsTokensAndLogsUserOut() = runTest {
        val dataStore = backgroundScope.createDataStore("decrypt_fail_hydrate.preferences_pb")
        val tokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )

        tokenManager.saveTokens("secret_access_token", "secret_refresh_token")
        tokenManager.saveUser("user_1", "test@example.com", "Test User")

        @Suppress("DEPRECATION")
        val newAeadKey = KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(Aead::class.java)

        val reinstalledTokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = newAeadKey
        )

        reinstalledTokenManager.hydrate()

        assertNull(reinstalledTokenManager.cachedAccessToken)
        assertNull(reinstalledTokenManager.accessToken.first())
        assertNull(reinstalledTokenManager.refreshToken.first())
        assertNull(reinstalledTokenManager.userId.first())
    }

    @Test
    fun testDecryptFailureOnFlowCollectionClearsTokens() = runTest {
        val dataStore = backgroundScope.createDataStore("decrypt_fail_flow.preferences_pb")
        val tokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )

        tokenManager.saveTokens("secret_access_token", "secret_refresh_token")

        val failingAead = object : Aead {
            override fun encrypt(plaintext: ByteArray, associatedData: ByteArray?): ByteArray {
                return plaintext
            }
            override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray?): ByteArray {
                throw GeneralSecurityException("Invalid key")
            }
        }

        val failingTokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = failingAead
        )

        val token = failingTokenManager.accessToken.first()

        assertNull(token)
        assertNull(failingTokenManager.cachedAccessToken)
        assertNull(failingTokenManager.refreshToken.first())
    }

    @Test
    fun testEncryptionFailureDoesNotPersistOrCachePlaintextTokens() = runTest {
        val dataStore = backgroundScope.createDataStore("encrypt_fail_tokens.preferences_pb")
        val failingAead = object : Aead {
            override fun encrypt(plaintext: ByteArray, associatedData: ByteArray?): ByteArray {
                throw GeneralSecurityException("Keystore unavailable")
            }

            override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray?): ByteArray {
                throw GeneralSecurityException("Keystore unavailable")
            }
        }
        val tokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = failingAead
        )

        try {
            tokenManager.saveTokens("secret_access", "secret_refresh")
            throw AssertionError("Expected encryption to fail closed")
        } catch (error: IllegalStateException) {
            assertEquals("Could not encrypt auth token", error.message)
        }

        assertNull(tokenManager.cachedAccessToken)
        val readableTokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )
        assertNull(readableTokenManager.accessToken.first())
        assertNull(readableTokenManager.refreshToken.first())
    }

    @Test
    fun testSaveAndClearTokensAndUser() = runTest {
        val dataStore = backgroundScope.createDataStore("clear_tokens.preferences_pb")
        val tokenManager = TokenManagerImpl(
            context = dummyContext,
            customDataStore = dataStore,
            customAead = validAead
        )

        tokenManager.saveTokens("access_abc", "refresh_xyz")
        tokenManager.saveUser("id_1", "user@test.com", "John Doe")

        assertEquals("id_1", tokenManager.userId.first())
        assertEquals("user@test.com", tokenManager.userEmail.first())
        assertEquals("John Doe", tokenManager.userFullName.first())

        tokenManager.clearTokens()

        assertNull(tokenManager.cachedAccessToken)
        assertNull(tokenManager.accessToken.first())
        assertNull(tokenManager.refreshToken.first())
        assertNull(tokenManager.userId.first())
        assertNull(tokenManager.userEmail.first())
        assertNull(tokenManager.userFullName.first())
    }
}
