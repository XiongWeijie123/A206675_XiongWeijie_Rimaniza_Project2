package com.example.ecotrack.repository

import com.example.ecotrack.data.EcoEntry
import com.example.ecotrack.data.ProfileSettings
import com.example.ecotrack.data.local.EcoEntryEntity
import com.example.ecotrack.data.local.EcoTrackDatabase
import com.example.ecotrack.data.local.ProfileEntity
import com.example.ecotrack.data.local.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Lab 5 - Repository between the ViewModel and Room.
 *
 * The ViewModel never touches the DAO directly. The repository:
 *   - exposes the database as cold Flows (so the UI observes changes),
 *   - maps entity rows to the domain models the screens already use,
 *   - hides the SQL details behind small, readable methods.
 *
 * That separation is the "MVVM + Repository + Room" architecture the lab asks
 * for, and it means a future cloud sync could be added here without touching
 * a single screen.
 */
class EcoRepository(private val database: EcoTrackDatabase) {

    private val entryDao = database.entryDao()
    private val profileDao = database.profileDao()

    /** All entries, oldest first - Room's Flow re-emits after every write. */
    val entries: Flow<List<EcoEntry>> =
        entryDao.observeAll().map { rows -> rows.map { row -> row.toDomain() } }

    /** The single profile row, with defaults when it has never been saved. */
    val profile: Flow<ProfileSettings> = profileDao.observe().map { row ->
        ProfileSettings(
            name = row?.name ?: "",
            dailyGoalLitres = row?.dailyGoal ?: ProfileSettings.DEFAULT_DAILY_GOAL
        )
    }

    suspend fun addEntry(activity: String, litres: Int, note: String, dateLabel: String) {
        entryDao.insert(
            EcoEntryEntity(
                activity = activity,
                litres = litres,
                note = note,
                dateLabel = dateLabel
            )
        )
    }

    suspend fun deleteEntry(id: Int) {
        entryDao.deleteById(id)
    }

    suspend fun clearEntries() {
        entryDao.clear()
    }

    suspend fun updateName(name: String) {
        val current = profileDao.get()
        profileDao.upsert(
            ProfileEntity(
                id = ProfileEntity.SINGLETON_ID,
                name = name,
                dailyGoal = current?.dailyGoal ?: ProfileSettings.DEFAULT_DAILY_GOAL
            )
        )
    }

    suspend fun updateDailyGoal(goal: Int) {
        val current = profileDao.get()
        profileDao.upsert(
            ProfileEntity(
                id = ProfileEntity.SINGLETON_ID,
                name = current?.name ?: "",
                dailyGoal = goal
            )
        )
    }
}
