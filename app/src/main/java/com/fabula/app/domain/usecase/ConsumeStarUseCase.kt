package com.fabula.app.domain.usecase

import com.fabula.app.core.common.DomainResult
import com.fabula.app.domain.repository.CreditsRepository
import javax.inject.Inject

/**
 * Deducts one star from the user's balance.
 *
 * Must only be called after a story has been successfully generated and saved
 * to avoid penalising the user for a failed generation.
 *
 * Returns [DomainResult.Error] if the user somehow has no stars left.
 */
class ConsumeStarUseCase @Inject constructor(
    private val repository: CreditsRepository,
) {
    suspend operator fun invoke(): DomainResult<Unit> =
        repository.consumeCredit()
}
