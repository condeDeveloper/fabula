package com.fabula.app.domain.usecase

import com.fabula.app.core.common.DomainResult
import com.fabula.app.domain.model.StoryGenerationResult
import com.fabula.app.domain.model.StoryInput
import com.fabula.app.domain.repository.StoryGeneratorRepository
import javax.inject.Inject

/**
 * Generates a story for the given [StoryInput].
 *
 * The repository implementation tries the remote AI backend first and falls back
 * to a local template generator when the network is unavailable.
 */
class GenerateStoryUseCase @Inject constructor(
    private val repository: StoryGeneratorRepository,
) {
    suspend operator fun invoke(input: StoryInput): DomainResult<StoryGenerationResult> =
        repository.generateStory(input)
}
