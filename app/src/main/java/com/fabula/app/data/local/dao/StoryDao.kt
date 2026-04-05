package com.fabula.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fabula.app.data.local.entity.StoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {

    /** Inserts or replaces a story. Returns the auto-generated row id. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(entity: StoryEntity): Long

    /** Reactive list of all stories, newest first. */
    @Query("SELECT * FROM stories ORDER BY createdAt DESC")
    fun getAllStories(): Flow<List<StoryEntity>>

    /** Reactive list of favourite stories, newest first. */
    @Query("SELECT * FROM stories WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteStories(): Flow<List<StoryEntity>>

    /** Single story lookup; returns null if not found. */
    @Query("SELECT * FROM stories WHERE id = :id LIMIT 1")
    suspend fun getStoryById(id: Long): StoryEntity?

    /** Flips the favourite flag without touching any other column. */
    @Query("UPDATE stories SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    /** Deletes a single story by id. */
    @Query("DELETE FROM stories WHERE id = :id")
    suspend fun deleteStoryById(id: Long)

    /**
     * Deletes every story in the table.
     * Debug helper — do not expose through [com.fabula.app.domain.repository.StoryRepository].
     */
    @Query("DELETE FROM stories")
    suspend fun deleteAllStories()
}
