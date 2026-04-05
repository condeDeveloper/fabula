package com.fabula.app.domain.repository

import com.fabula.app.domain.model.Story
import kotlinx.coroutines.flow.Flow

/**
 * Contract for persisting and querying [Story] objects.
 * Implemented in the data layer against Room.
 */
interface StoryRepository {

    /** Emits the full story list, updated whenever the database changes. */
    fun getAllStories(): Flow<List<Story>>

    /** Emits only favourite stories, updated reactively. */
    fun getFavoriteStories(): Flow<List<Story>>

    /** Returns a single story by [id], or null if not found. */
    suspend fun getStoryById(id: Long): Story?

    /**
     * Persists a story and returns the auto-generated row id.
     * Pass [story] with [Story.id] = 0 for a new record; non-zero id updates.
     */
    suspend fun saveStory(story: Story): Long

    /** Permanently removes the story with the given [id]. */
    suspend fun deleteStory(id: Long)

    /** Flips the favourite flag for the story with the given [id]. */
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean)
}
