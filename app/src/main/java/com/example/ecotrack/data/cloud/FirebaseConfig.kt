package com.example.ecotrack.data.cloud

/**
 * Project 2 - Firebase configuration.
 *
 * The app initialises Firebase manually from these three values (see
 * CommunityRepository.initFirestore), so no google-services.json is required to
 * compile or run. This snapshot is configured for the real Firebase project
 * `ecotrack-a206675` with a Firestore database in asia-southeast1.
 *
 * To use a different project:
 *   1. Create a free project at https://console.firebase.google.com
 *   2. Add an Android app with package name com.example.ecotrack
 *   3. Project settings -> General -> Your apps -> copy projectId, appId, apiKey
 *   4. Firestore Database -> Create database -> start in test mode
 *   5. Paste the three values below and rebuild.
 *
 * For a completely credential-free local demo, set [USE_EMULATOR] to true and
 * run `firebase emulators:start --only firestore --project demo-ecotrack` on
 * the development machine. The Android emulator reaches that host through
 * 10.0.2.2; the code path is still the real Firebase Firestore SDK.
 */
object FirebaseConfig {

    const val PROJECT_ID = "ecotrack-a206675"
    const val APPLICATION_ID = "1:560974858497:android:73fbcf02f282d67676f300"
    const val API_KEY = "AIzaSyDL8eniTxJlQNgyADk6s0hWBJ2Ge_fHR2M"

    /**
     * Local Firebase Emulator Suite switch. Keep false for the submitted app:
     * the marker should see the real cloud project. Set true only while
     * testing without credentials.
     */
    const val USE_EMULATOR = false
    const val EMULATOR_HOST = "10.0.2.2"
    const val EMULATOR_PORT = 8080

    /** Project id used when the emulator is switched on. */
    const val EMULATOR_PROJECT_ID = "demo-ecotrack"

    /** True when the three values above have been replaced with real ones. */
    val hasRemoteConfig: Boolean
        get() = !PROJECT_ID.startsWith("YOUR_") &&
            !API_KEY.startsWith("YOUR_") &&
            !APPLICATION_ID.startsWith("1:0000")

    /** True when either real cloud credentials or the local emulator are ready. */
    val isConfigured: Boolean
        get() = hasRemoteConfig || USE_EMULATOR

    /** Values actually handed to FirebaseApp.initializeApp. */
    val projectId: String get() = if (USE_EMULATOR) EMULATOR_PROJECT_ID else PROJECT_ID
    val applicationId: String
        get() = if (USE_EMULATOR) "1:123456789012:android:abcdef1234567890" else APPLICATION_ID
    val apiKey: String get() = if (USE_EMULATOR) "AIzaSyDUMMY-EMULATOR-KEY" else API_KEY
}
