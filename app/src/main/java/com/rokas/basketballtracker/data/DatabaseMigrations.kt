package com.rokas.basketballtracker.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE sessions ADD COLUMN note TEXT")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE batch_entries ADD COLUMN isExact INTEGER NOT NULL DEFAULT 1")
        database.execSQL("ALTER TABLE shot_attempts ADD COLUMN isExact INTEGER NOT NULL DEFAULT 1")
    }
}
