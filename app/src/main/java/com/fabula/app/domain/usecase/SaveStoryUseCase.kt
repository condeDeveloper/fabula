package com.fabula.app.domain.usecase

import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.StoryRepository
import javax.inject.Inject

/** Persists a [Story] to local Room storage and returns its auto-generated id. */
class SaveStoryUseCase @Inject constructor(
    private val repository: StoryRepository,
) {
    suspend operator fun invoke(story: Story): Long =
        repository.saveStory(story)
}
