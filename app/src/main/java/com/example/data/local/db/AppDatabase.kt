package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      AttemptEntity::class,
      MasteryEntity::class,
      CaseFileEntity::class,
      AchievementEntity::class,
      UserProfileEntity::class,
      ContentVersionEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun learningDao(): LearningDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "karagah_yadgiri_db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
