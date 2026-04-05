package com.fabula.app.core.di

import com.fabula.app.data.remote.datasource.RemoteStoryDataSource
import com.fabula.app.data.remote.datasource.RemoteStoryDataSourceImpl
import com.fabula.app.data.repository.CreditsRepositoryImpl
import com.fabula.app.data.repository.StoryGeneratorRepositoryImpl
import com.fabula.app.data.repository.StoryRepositoryImpl
import com.fabula.app.domain.repository.CreditsRepository
import com.fabula.app.domain.repository.StoryGeneratorRepository
import com.fabula.app.domain.repository.StoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds interfaces (domain / data) to their implementations.
 * Uses @Binds instead of @Provides — no body needed, zero boilerplate.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindStoryRepository(impl: StoryRepositoryImpl): StoryRepository

    @Binds @Singleton
    abstract fun bindCreditsRepository(impl: CreditsRepositoryImpl): CreditsRepository

    @Binds @Singleton
    abstract fun bindStoryGeneratorRepository(impl: StoryGeneratorRepositoryImpl): StoryGeneratorRepository

    @Binds @Singleton
    abstract fun bindRemoteStoryDataSource(impl: RemoteStoryDataSourceImpl): RemoteStoryDataSource
}
