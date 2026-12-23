package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        GratitudeMomentEntity::class,
        SavedBookEntity::class,
        JournalEntryEntity::class,
        SharedReflectionEntity::class,
        ReportedPostEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class InnerRoomDatabase : RoomDatabase() {
    abstract fun innerRoomDao(): InnerRoomDao

    companion object {
        @Volatile
        private var INSTANCE: InnerRoomDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `inner_room_reported` (" +
                        "`postId` TEXT NOT NULL, " +
                        "`reportedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`postId`))"
                )
            }
        }

        fun getInstance(context: Context): InnerRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    InnerRoomDatabase::class.java,
                    "inner_room.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
