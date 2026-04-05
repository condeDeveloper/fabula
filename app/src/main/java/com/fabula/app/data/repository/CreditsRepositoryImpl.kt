package com.fabula.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import com.fabula.app.core.common.DomainResult
import com.fabula.app.domain.repository.CreditsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class CreditsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : CreditsRepository {

    // ── Keys ─────────────────────────────────────────────────────────────────

    private object Keys {
        val REMAINING_STARS     = intPreferencesKey("remaining_stars")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_completed")
    }

    // ── Stars ─────────────────────────────────────────────────────────────────

    override fun getRemainingCredits(): Flow<Int> =
        dataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[Keys.REMAINING_STARS] ?: INITIAL_STARS }

    override suspend fun consumeCredit(): DomainResult<Unit> {
        return try {
            val current = dataStore.data.first()[Keys.REMAINING_STARS] ?: INITIAL_STARS
            if (current <= 0) {
                return DomainResult.Error("No stars remaining")
            }
            dataStore.edit { prefs -> prefs[Keys.REMAINING_STARS] = current - 1 }
            DomainResult.Success(Unit)
        } catch (e: IOException) {
            DomainResult.Error("Failed to consume credit: ${e.message}", e)
        }
    }

    override suspend fun addCredits(count: Int) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.REMAINING_STARS] ?: INITIAL_STARS
            prefs[Keys.REMAINING_STARS] = current + count
        }
    }

    override suspend fun resetCredits() {
        dataStore.edit { prefs -> prefs[Keys.REMAINING_STARS] = INITIAL_STARS }
    }

    // ── Onboarding ────────────────────────────────────────────────────────────

    override fun isOnboardingCompleted(): Flow<Boolean> =
        dataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[Keys.ONBOARDING_COMPLETE] ?: false }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs -> prefs[Keys.ONBOARDING_COMPLETE] = completed }
    }

    companion object {
        const val INITIAL_STARS = 3
    }
}
