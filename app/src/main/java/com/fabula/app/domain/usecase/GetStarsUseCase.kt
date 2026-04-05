package com.fabula.app.domain.usecase

import com.fabula.app.domain.repository.CreditsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Emits the current remaining star count as a reactive [Flow]. */
class GetStarsUseCase @Inject constructor(
    private val repository: CreditsRepository,
) {
    operator fun invoke(): Flow<Int> =
        repository.getRemainingCredits()
}
