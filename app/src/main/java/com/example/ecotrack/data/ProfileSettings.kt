package com.example.ecotrack.data

/**
 * Lab 5 - the user's persisted settings, read from the single `profile` row.
 *
 * In Project 1 these two values lived only in the ViewModel, so they vanished
 * when the process died. They are now stored in Room and survive an app restart.
 */
data class ProfileSettings(
    val name: String = "",
    val dailyGoalLitres: Int = DEFAULT_DAILY_GOAL
) {
    companion object {
        const val DEFAULT_DAILY_GOAL = 20
        const val MIN_GOAL = 5
        const val MAX_GOAL = 100
    }
}
