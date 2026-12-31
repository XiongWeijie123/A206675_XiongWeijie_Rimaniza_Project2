package com.example.ecotrack.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Lab 5 - DAO for the single profile row (name + daily goal).
 *
 * @Upsert inserts when the id is new and updates when it exists, so there is
 * always at most one profile row with id = 0.
 */
@Dao
interface ProfileDao {

    @Query("SELECT * FROM profile WHERE id = 0")
    fun observe(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 0")
    suspend fun get(): ProfileEntity?

    @Upsert
    suspend fun upsert(profile: ProfileEntity)
}
