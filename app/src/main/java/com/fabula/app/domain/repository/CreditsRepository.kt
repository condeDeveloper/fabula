package com.fabula.app.domain.repository

import com.fabula.app.core.common.DomainResult
import kotlinx.coroutines.flow.Flow

/**
 * Contract for managing the user's story-generation stars and onboarding state.
 * Both are persisted in DataStore so they survive app restarts.
 */
interface CreditsRepository {

    // ── Stars (credits) ──────────────────────────────────────────────────────

    /** Emits the current remaining star count, updated reactively. */
    fun getRemainingCredits(): Flow<Int>

    /**
     * Decrements the star count by one.
     * Returns [DomainResult.Error] if the user has no stars left.
     */
    suspend fun consumeCredit(): DomainResult<Unit>

    /** Adds [count] stars (e.g. on first install or after a purchase). */
    suspend fun addCredits(count: Int)

    /**
     * Resets stars to the initial value.
     * Intended for debug builds and QA only — never call from production billing code.
     * When Billing is added, grant stars via [addCredits] instead.
     */
    suspend fun resetCredits()

    // ── Onboarding ───────────────────────────────────────────────────────────

    /** Emits whether the user has completed the onboarding flow. */
    fun isOnboardingCompleted(): Flow<Boolean>

    /** Marks onboarding as complete (or resets it for testing when [completed] = false). */
    suspend fun setOnboardingCompleted(completed: Boolean = true)
}
