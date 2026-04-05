package com.fabula.app.domain.repository

import com.fabula.app.core.common.DomainResult
import com.fabula.app.domain.model.StoryGenerationResult
import com.fabula.app.domain.model.StoryInput

/**
 * Contract for generating stories.
 *
 * The implementation (data layer) calls the remote AI API and falls back to a
 * local template generator when the network is unavailable or the call fails.
 * Either way, the caller always receives a valid [StoryGenerationResult] on success.
 */
interface StoryGeneratorRepository {

    /**
     * Generate a story for the given [input].
     *
     * @return [DomainResult.Success] with a fully populated [StoryGenerationResult],
     *         or [DomainResult.Error] if both AI and fallback are unavailable.
     */
    suspend fun generateStory(input: StoryInput): DomainResult<StoryGenerationResult>
}
