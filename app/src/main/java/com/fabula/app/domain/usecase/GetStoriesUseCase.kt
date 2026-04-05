package com.fabula.app.domain.usecase

import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.StoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Emits the full ordered list of saved stories as a reactive [Flow]. */
class GetStoriesUseCase @Inject constructor(
    private val repository: StoryRepository,
) {
    operator fun invoke(): Flow<List<Story>> =
        repository.getAllStories()
}
