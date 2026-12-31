package com.example.ecotrack.data

/**
 * Lab 4 - Task 2: the data class that models one eco action.
 *
 * It is the single source of truth that the [com.example.ecotrack.viewmodel.EcoViewModel]
 * stores and that every screen reads from.
 *
 * @param id        unique key, also the value carried through the navigation route
 * @param activity  which challenge the user completed (e.g. "Save water")
 * @param litres    how much water was saved, in litres
 * @param note      optional free-text note written by the user
 * @param dateLabel human readable date the entry was logged on
 */
data class EcoEntry(
    val id: Int,
    val activity: String,
    val litres: Int,
    val note: String,
    val dateLabel: String
)
