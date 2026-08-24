package com.dangtho.quizeme.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.dangtho.quizeme.domain.repository.OnboardingRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val ONBOARDING_PREFERENCES_NAME = "onboarding_preferences"
private val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
private val Context.onboardingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = ONBOARDING_PREFERENCES_NAME,
)

class DataStoreOnboardingRepository(context: Context) : OnboardingRepository {
    private val dataStore = context.applicationContext.onboardingDataStore

    override fun observeCompleted(): Flow<Boolean> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[HAS_COMPLETED_ONBOARDING] ?: false }

    override suspend fun setCompleted() {
        dataStore.edit { preferences ->
            preferences[HAS_COMPLETED_ONBOARDING] = true
        }
    }
}
