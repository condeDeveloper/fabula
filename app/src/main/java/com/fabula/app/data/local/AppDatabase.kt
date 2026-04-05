package com.fabula.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.fabula.app.data.local.converter.MagicWordConverter
import com.fabula.app.data.local.dao.StoryDao
import com.fabula.app.data.local.entity.StoryEntity

@Database(
    entities = [StoryEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(MagicWordConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun storyDao(): StoryDao
}
