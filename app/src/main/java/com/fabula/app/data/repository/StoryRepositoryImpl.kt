package com.fabula.app.data.repository

import com.fabula.app.data.local.dao.StoryDao
import com.fabula.app.data.local.mapper.toDomain
import com.fabula.app.data.local.mapper.toEntity
import com.fabula.app.domain.model.Story
import com.fabula.app.domain.repository.StoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class StoryRepositoryImpl @Inject constructor(
    private val storyDao: StoryDao,
) : StoryRepository {

    override fun getAllStories(): Flow<List<Story>> =
        storyDao.getAllStories().map { entities -> entities.map { it.toDomain() } }

    override fun getFavoriteStories(): Flow<List<Story>> =
        storyDao.getFavoriteStories().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getStoryById(id: Long): Story? =
        storyDao.getStoryById(id)?.toDomain()

    override suspend fun saveStory(story: Story): Long =
        storyDao.insertStory(story.toEntity())

    override suspend fun deleteStory(id: Long) =
        storyDao.deleteStoryById(id)

    override suspend fun toggleFavorite(id: Long, isFavorite: Boolean) =
        storyDao.updateFavorite(id, isFavorite)
}
