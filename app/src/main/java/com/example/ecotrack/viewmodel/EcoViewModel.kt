package com.example.ecotrack.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotrack.EcoTrackApplication
import com.example.ecotrack.data.ActivityTotal
import com.example.ecotrack.data.EcoChallenges
import com.example.ecotrack.data.EcoEntry
import com.example.ecotrack.data.LogDraft
import com.example.ecotrack.data.ProfileSettings
import com.example.ecotrack.data.cloud.CommunityItem
import com.example.ecotrack.data.remote.WeatherUiState
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Lab 5 - the ONE ViewModel of the app, now backed by Room.
 *
 * What changed from Project 1:
 *   - `entries` and `profile` are no longer mutableStateOf lists in memory.
 *     They come from Room through EcoRepository, exposed as StateFlow, so the
 *     screens collect them with collectAsStateWithLifecycle().
 *   - every write (add / delete / rename / goal) is a suspend call to the
 *     repository, launched in viewModelScope. Room runs it off the main thread.
 *   - the numbers survive a full app restart: close the app, reopen it, and
 *     the same list is read back from ecotrack.db.
 *
 * What did NOT change: the UI code and the navigation routes. That is the
 * point of MVVM - swapping the storage engine stayed inside the ViewModel /
 * repository layer.
 */
class EcoViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as EcoTrackApplication
    private val repository = app.repository
    private val weatherRepository = app.weatherRepository
    private val communityRepository = app.communityRepository
    private val locationProvider = app.locationProvider

    /**
     * All entries, observed from Room. Re-emits after every insert/delete.
     * Eagerly (not WhileSubscribed) so the last value is always available:
     * pushed screens such as Goals read the cached goal immediately.
     */
    val entries: StateFlow<List<EcoEntry>> = repository.entries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    /** Name + daily goal, observed from the single `profile` row in Room. */
    val profile: StateFlow<ProfileSettings> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ProfileSettings()
    )

    // The form draft is intentionally NOT in the database: it is an unfinished
    // input, not saved data, so Compose state in the ViewModel is the right home.
    var draft by mutableStateOf(LogDraft())
        private set

    /** Set when a save is rejected, cleared as soon as the user edits the form. */
    var draftError by mutableStateOf<String?>(null)
        private set

    // ---------------------------------------------------------------
    // Project 2: live weather (GPS + Retrofit) and cloud community (Firestore)
    // ---------------------------------------------------------------

    /** State of the "Live & Location" screen: idle / loading / success / error. */
    var weatherState by mutableStateOf<WeatherUiState>(WeatherUiState.Idle)
        private set

    /** Newest shared records from the Firestore `community_bank` collection. */
    var communityItems by mutableStateOf<List<CommunityItem>>(emptyList())
        private set

    /** One-line status under the share button (success, failure, "not configured"). */
    var communityMessage by mutableStateOf<String?>(null)
        private set

    var communityLoading by mutableStateOf(false)
        private set

    val communityConfigured: Boolean get() = communityRepository.isConfigured

    val hasLocationPermission: Boolean get() = locationProvider.hasPermission()

    private var communityListener: ListenerRegistration? = null

    // ---------------------------------------------------------------
    // Derived values. These read the current StateFlow values; the screens
    // collect `entries` / `profile` at the top so they recompose when they change.
    // ---------------------------------------------------------------

    val trackerName: String get() = profile.value.name

    val dailyGoalLitres: Int get() = profile.value.dailyGoalLitres

    val entryCount: Int get() = entries.value.size

    val totalLitres: Int get() = entries.value.sumOf { entry -> entry.litres }

    val remainingLitres: Int get() = (dailyGoalLitres - totalLitres).coerceAtLeast(0)

    val progress: Float
        get() = if (dailyGoalLitres <= 0) {
            0f
        } else {
            (totalLitres.toFloat() / dailyGoalLitres.toFloat()).coerceIn(0f, 1f)
        }

    val goalReached: Boolean get() = entryCount > 0 && totalLitres >= dailyGoalLitres

    val averageLitres: Int
        get() = if (entryCount == 0) 0 else (totalLitres.toFloat() / entryCount).roundToInt()

    val co2GramsSaved: Int get() = (totalLitres * GRAMS_OF_CO2_PER_LITRE).roundToInt()

    val activityTotals: List<ActivityTotal>
        get() = entries.value
            .groupBy { entry -> entry.activity }
            .map { (activity, list) ->
                ActivityTotal(
                    activity = activity,
                    emoji = emojiFor(activity),
                    litres = list.sumOf { entry -> entry.litres },
                    entries = list.size
                )
            }
            .sortedByDescending { total -> total.litres }

    val badge: String
        get() = when {
            goalReached -> "Water Warrior"
            totalLitres >= dailyGoalLitres / 2 -> "Green Sprout"
            totalLitres > 0 -> "Eco Starter"
            else -> "Newcomer"
        }

    val projectedTotalLitres: Int get() = totalLitres + (draft.litres ?: 0)

    // ---------------------------------------------------------------
    // Intent functions
    // ---------------------------------------------------------------

    fun updateTrackerName(name: String) {
        val trimmed = name.trim()
        viewModelScope.launch { repository.updateName(trimmed) }
    }

    fun setDailyGoal(litres: Int) {
        viewModelScope.launch {
            repository.updateDailyGoal(litres.coerceIn(MIN_GOAL, MAX_GOAL))
        }
    }

    fun selectActivity(activity: String) {
        draft = draft.copy(activity = activity)
        draftError = null
    }

    fun updateLitresInput(input: String) {
        val digitsOnly = input.filter { character -> character.isDigit() }.take(3)
        draft = draft.copy(litresInput = digitsOnly)
        draftError = null
    }

    fun updateNote(note: String) {
        draft = draft.copy(note = note.take(MAX_NOTE_LENGTH))
        draftError = null
    }

    fun clearDraft() {
        draft = LogDraft()
        draftError = null
    }

    /**
     * Validates the draft synchronously, then inserts it into Room on a
     * coroutine. Returns true when the input was accepted, so the caller can
     * navigate away immediately; the new row appears through the Room Flow.
     */
    fun saveDraft(): Boolean {
        val litres = draft.litres
        if (litres == null || litres <= 0) {
            draftError = "Enter how many litres you saved (1 or more)."
            return false
        }
        if (litres > LogDraft.MAX_LITRES) {
            draftError = "That looks too large - keep it under ${LogDraft.MAX_LITRES} L."
            return false
        }
        if (draft.activity.isBlank()) {
            draftError = "Pick an activity first."
            return false
        }

        val activity = draft.activity
        val note = draft.note.trim()
        val dateLabel = todayLabel()
        viewModelScope.launch {
            repository.addEntry(
                activity = activity,
                litres = litres,
                note = note,
                dateLabel = dateLabel
            )
        }
        draft = LogDraft(activity = activity)
        draftError = null
        return true
    }

    fun entryById(id: Int): EcoEntry? =
        entries.value.firstOrNull { entry -> entry.id == id }

    fun deleteEntry(id: Int) {
        viewModelScope.launch { repository.deleteEntry(id) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearEntries() }
        clearDraft()
    }

    // ---------------------------------------------------------------
    // Project 2: sensor + API
    // ---------------------------------------------------------------

    /**
     * Sensor path: read the device GPS fix, then call the Open-Meteo REST API
     * with those coordinates. The permission is checked here; the screen asks
     * for it before calling this function.
     */
    fun fetchWeatherFromDevice() {
        if (!locationProvider.hasPermission()) {
            weatherState = WeatherUiState.Error(
                "Location permission is not granted. Tap the GPS button and allow it."
            )
            return
        }
        weatherState = WeatherUiState.Loading
        viewModelScope.launch {
            val location = locationProvider.currentLocation()
            if (location == null) {
                weatherState = WeatherUiState.Error(
                    "No location fix yet. On an emulator run: adb emu geo fix 101.6869 3.1390"
                )
                return@launch
            }
            loadWeather(location.latitude, location.longitude, location.sourceLabel)
        }
    }

    /** Fallback for demos without a GPS fix: Kuala Lumpur city centre. */
    fun fetchWeatherForKualaLumpur() {
        weatherState = WeatherUiState.Loading
        viewModelScope.launch { loadWeather(3.1390, 101.6869, "Kuala Lumpur (fallback)") }
    }

    private suspend fun loadWeather(latitude: Double, longitude: Double, source: String) {
        weatherRepository.forecast(latitude, longitude)
            .onSuccess { info ->
                weatherState = WeatherUiState.Success(
                    info = info,
                    latitude = latitude,
                    longitude = longitude,
                    source = source
                )
            }
            .onFailure { error ->
                weatherState = WeatherUiState.Error(
                    "Could not load weather: ${error.message ?: "unknown error"}"
                )
            }
    }

    // ---------------------------------------------------------------
    // Project 2: cloud (Firestore)
    // ---------------------------------------------------------------

    /** Start listening to the shared community collection (safe to call twice). */
    fun startCommunityFeed() {
        if (communityListener != null) return
        if (!communityRepository.isConfigured) {
            communityMessage = "Firestore is not configured yet - paste projectId, appId and " +
                "apiKey into data/cloud/FirebaseConfig.kt (README section Firebase)."
            communityLoading = false
            return
        }
        communityLoading = true
        communityListener = communityRepository.observeLatest { result ->
            result.onSuccess { items ->
                communityItems = items
                communityLoading = false
            }.onFailure { error ->
                communityLoading = false
                communityMessage = "Could not load the community feed: ${error.message ?: "unknown error"}"
            }
        }
    }

    fun stopCommunityFeed() {
        communityListener?.remove()
        communityListener = null
    }

    /** Share the newest local entry to the public Firestore collection. */
    fun shareLatestEntry() {
        val latest = entries.value.lastOrNull()
        if (latest == null) {
            communityMessage = "Save an entry first, then share it."
            return
        }
        if (!communityRepository.isConfigured) {
            communityMessage = "Firestore is not configured yet - see the README's Firebase section."
            return
        }
        communityMessage = "Sharing..."
        val item = CommunityItem(
            contributor = profile.value.name.ifBlank { "Eco friend" },
            activity = latest.activity,
            litres = latest.litres,
            note = latest.note,
            dateLabel = latest.dateLabel,
            createdAt = System.currentTimeMillis()
        )
        communityRepository.share(item) { result ->
            communityMessage = result.fold(
                onSuccess = { "Shared to the community bank." },
                onFailure = { error -> "Share failed: ${error.message ?: "unknown error"}" }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        communityListener?.remove()
        communityListener = null
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private fun todayLabel(): String =
        SimpleDateFormat("EEE, d MMM yyyy", Locale.ENGLISH).format(Date())

    private fun emojiFor(activity: String): String =
        EcoChallenges.all.firstOrNull { challenge -> challenge.title == activity }?.emoji ?: "\uD83C\uDF31"

    companion object {
        const val DEFAULT_DAILY_GOAL = ProfileSettings.DEFAULT_DAILY_GOAL
        const val MIN_GOAL = ProfileSettings.MIN_GOAL
        const val MAX_GOAL = ProfileSettings.MAX_GOAL
        const val MAX_NOTE_LENGTH = 120

        /** 0.0233 kWh per litre (20->40 C) x 0.585 kg CO2/kWh ~= 13.6 g per litre. */
        const val GRAMS_OF_CO2_PER_LITRE = 13.6

        const val CO2_NOTE =
            "Estimate: 0.0233 kWh of heating energy per litre (20->40 C) x 0.585 kg CO2/kWh " +
                "for the Malaysian grid, so about 13.6 g CO2 avoided per litre saved."
    }
}
