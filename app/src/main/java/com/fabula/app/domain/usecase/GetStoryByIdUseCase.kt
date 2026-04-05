package com.fabula.app.domain.usecase

import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.StoryRepository
import javax.inject.Inject

/** Returns a single [Story] by [id], or null if it does not exist. */
class GetStoryByIdUseCase @Inject constructor(
    private val repository: StoryRepository,
) {
    suspend operator fun invoke(id: Long): Story? =
        repository.getStoryById(id)
}
