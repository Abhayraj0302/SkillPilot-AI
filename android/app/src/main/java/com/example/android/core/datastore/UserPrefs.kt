package com.example.android.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPrefs @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val ONBOARDING_DONE_KEY = booleanPreferencesKey("onboarding_done")
    }

    val onboardingDone: Flow<Boolean> = context.userPrefsDataStore.data.map { preferences ->
        preferences[ONBOARDING_DONE_KEY] ?: false
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.userPrefsDataStore.edit { preferences ->
            preferences[ONBOARDING_DONE_KEY] = done
        }
    }
}
