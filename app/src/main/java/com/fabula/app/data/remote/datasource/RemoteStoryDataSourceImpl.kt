package com.fabula.app.data.remote.datasource

import com.fabula.app.data.remote.StoryApiService
import com.fabula.app.data.remote.dto.toDomain
import com.fabula.app.data.remote.dto.toRequestDto
import com.fabula.app.domain.model.StoryGenerationResult
import com.fabula.app.domain.model.StoryInput
import javax.inject.Inject

class RemoteStoryDataSourceImpl @Inject constructor(
    private val api: StoryApiService,
) : RemoteStoryDataSource {

    override suspend fun generateStory(input: StoryInput): StoryGenerationResult =
        api.generateStory(input.toRequestDto()).toDomain()
}
