package com.example.ecotrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ecotrack.data.EcoEntry

/**
 * Lab 5 - Room Entity for one saved eco action.
 *
 * An @Entity is a class Room maps to one SQLite table (`entries`). The
 * autoGenerate primary key lets SQLite assign the id on insert, so the same
 * entry keeps the same id across app restarts - that id is what the detail
 * route `entry/{entryId}` uses.
 *
 * The domain model [EcoEntry] stays unchanged for the UI; [toDomain] is the
 * only translation between the database row and the model the screens use.
 */
@Entity(tableName = "entries")
data class EcoEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val activity: String,
    val litres: Int,
    val note: String,
    val dateLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)

/** Room row -> model used by the ViewModel and the screens. */
fun EcoEntryEntity.toDomain(): EcoEntry = EcoEntry(
    id = id,
    activity = activity,
    litres = litres,
    note = note,
    dateLabel = dateLabel
)
