package com.fabula.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fabula.app.domain.model.MagicWord

/**
 * Room entity for persisted stories.
 *
 * [magicWords] is stored as a JSON string in the database via [com.fabula.app.data.local.converter.MagicWordConverter].
 * All other fields map 1-to-1 with the [com.fabula.app.domain.model.Story] domain model.
 */
@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val createdAt: Long,
    val protagonistName: String,
    val age: Int,
    val theme: String,
    val isFavorite: Boolean = false,
    val magicWords: List<MagicWord>,   // serialised to JSON by MagicWordConverter
)
