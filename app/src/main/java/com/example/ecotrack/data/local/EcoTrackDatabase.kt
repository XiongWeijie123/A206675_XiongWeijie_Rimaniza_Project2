package com.example.ecotrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Lab 5 - the Room database.
 *
 * A singleton: building the database is expensive and there must be exactly one
 * connection to `ecotrack.db` per process, otherwise two Room instances could
 * write to the same file at the same time.
 *
 * `version = 1` and `exportSchema = false` keep this lab simple: there is no
 * migration yet because the schema has never changed.
 */
@Database(
    entities = [EcoEntryEntity::class, ProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class EcoTrackDatabase : RoomDatabase() {

    abstract fun entryDao(): EcoEntryDao

    abstract fun profileDao(): ProfileDao

    companion object {
        private const val DATABASE_NAME = "ecotrack.db"

        @Volatile
        private var instance: EcoTrackDatabase? = null

        fun getInstance(context: Context): EcoTrackDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EcoTrackDatabase::class.java,
                    DATABASE_NAME
                ).build().also { database -> instance = database }
            }
    }
}
