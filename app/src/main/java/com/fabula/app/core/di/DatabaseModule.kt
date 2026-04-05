package com.fabula.app.core.di

import android.content.Context
import androidx.room.Room
import com.fabula.app.data.local.AppDatabase
import com.fabula.app.data.local.converter.MagicWordConverter
import com.fabula.app.data.local.dao.StoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        magicWordConverter: MagicWordConverter,
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "fabula.db",
        )
            .addTypeConverter(magicWordConverter)
            // Schema changes during development destroy and recreate the DB.
            // Replace with proper migrations before shipping.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    @Singleton
    fun provideStoryDao(database: AppDatabase): StoryDao = database.storyDao()
}
