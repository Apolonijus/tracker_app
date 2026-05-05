package com.rokas.basketballtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SessionEntity::class, ShotTypeEntity::class, BatchEntryEntity::class, ShotAttemptEntity::class],
    version = 5,
    exportSchema = true
)
abstract class BasketballDatabase : RoomDatabase() {
    abstract fun basketballDao(): BasketballDao

    companion object {
        @Volatile
        private var instance: BasketballDatabase? = null

        fun getInstance(context: Context): BasketballDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BasketballDatabase::class.java,
                    "basketball_tracker.db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigrationFrom(1, 2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
