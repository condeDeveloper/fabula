package com.fabula.app.domain.usecase

import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.StoryRepository
import javax.inject.Inject

/** Flips the [Story.isFavorite] flag and persists the change. */
class ToggleFavoriteUseCase @Inject constructor(
    private val repository: StoryRepository,
) {
    suspend operator fun invoke(story: Story) {
        repository.toggleFavorite(story.id, !story.isFavorite)
    }
}
