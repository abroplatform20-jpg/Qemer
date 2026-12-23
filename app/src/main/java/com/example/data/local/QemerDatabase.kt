package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerProgressEntity::class, BoardHistoryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class QemerDatabase : RoomDatabase() {
    abstract fun qemerDao(): QemerDao

    companion object {
        @Volatile
        private var INSTANCE: QemerDatabase? = null

        fun getInstance(context: Context): QemerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QemerDatabase::class.java,
                    "qemer_save_db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
