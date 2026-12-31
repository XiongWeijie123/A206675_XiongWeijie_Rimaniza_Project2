package com.example.ecotrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Lab 5 - DAO (Data Access Object) for entry rows.
 *
 * A DAO is the only place that writes SQL. Room generates the implementation
 * at compile time (via KSP) from these annotations:
 *
 *   - observeAll() returns a Flow<List<...>>, so the UI re-renders by itself
 *     whenever the `entries` table changes - no manual refresh needed.
 *   - every write is a `suspend` function, so Room runs it on its own executor
 *     and never blocks the main thread.
 */
@Dao
interface EcoEntryDao {

    /** Every entry, oldest first. Flow emits again on every insert/delete. */
    @Query("SELECT * FROM entries ORDER BY id ASC")
    fun observeAll(): Flow<List<EcoEntryEntity>>

    /** One row by primary key - used by tests and the detail screen. */
    @Query("SELECT * FROM entries WHERE id = :id LIMIT 1")
    suspend fun findById(id: Int): EcoEntryEntity?

    /** Returns the new row id, assigned by SQLite (autoGenerate). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: EcoEntryEntity): Long

    @Delete
    suspend fun delete(entry: EcoEntryEntity)

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM entries")
    suspend fun clear()
}
