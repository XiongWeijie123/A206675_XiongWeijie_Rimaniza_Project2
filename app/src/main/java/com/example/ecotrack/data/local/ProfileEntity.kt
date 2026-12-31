package com.example.ecotrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ecotrack.data.ProfileSettings

/**
 * Lab 5 - Room Entity for the user's settings.
 *
 * The profile is a single row with a fixed primary key (id = 0), so saving a
 * new name or goal is an UPSERT rather than an insert that keeps growing.
 */
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val name: String = "",
    val dailyGoal: Int = ProfileSettings.DEFAULT_DAILY_GOAL
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
