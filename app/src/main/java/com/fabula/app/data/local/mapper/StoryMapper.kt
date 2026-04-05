package com.fabula.app.data.local.mapper

import com.fabula.app.data.local.entity.StoryEntity
import com.fabula.app.domain.model.Story

/**
 * Mappers between [StoryEntity] (Room / data layer) and [Story] (domain layer).
 *
 * Kept as top-level extension functions so they can be used without instantiating
 * an object, and so each layer stays free of the other's imports.
 */

fun StoryEntity.toDomain(): Story = Story(
    id = id,
    title = title,
    content = content,
    createdAt = createdAt,
    protagonistName = protagonistName,
    age = age,
    theme = theme,
    isFavorite = isFavorite,
    magicWords = magicWords,   // already List<MagicWord> after TypeConverter
)

fun Story.toEntity(): StoryEntity = StoryEntity(
    id = id,
    title = title,
    content = content,
    createdAt = createdAt,
    protagonistName = protagonistName,
    age = age,
    theme = theme,
    isFavorite = isFavorite,
    magicWords = magicWords,
)
