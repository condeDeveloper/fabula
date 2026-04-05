package com.fabula.app.data.remote.datasource

import com.fabula.app.domain.model.StoryGenerationResult
import com.fabula.app.domain.model.StoryInput

/**
 * Abstraction over the remote story generation service.
 *
 * Keeping this interface separate from [StoryGeneratorRepository] means the
 * provider (Cloudflare Worker, OpenAI, local mock, …) can be swapped by
 * providing a different implementation without touching repository or domain code.
 *
 * Throws on failure — error mapping is the repository's responsibility.
 */
interface RemoteStoryDataSource {
    suspend fun generateStory(input: StoryInput): StoryGenerationResult
}
