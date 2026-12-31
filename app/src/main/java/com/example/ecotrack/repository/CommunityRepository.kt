package com.example.ecotrack.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import com.example.ecotrack.data.cloud.CommunityItem
import com.example.ecotrack.data.cloud.FirebaseConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

/**
 * Project 2 - Cloud repository: Firebase Firestore "Community Water Bank".
 *
 * The local log (Room) is private to one phone. This repository is the shared
 * half of the app: a user can donate one saved record to a public collection
 * `community_bank`, and every phone listening to that collection sees the new
 * record live (Firestore pushes changes through the SnapshotListener).
 *
 * Firebase is initialised manually from [FirebaseConfig], so the project
 * compiles without a google-services.json. When the placeholders are still in
 * place, [isConfigured] is false and the Community screen explains what to do.
 */
class CommunityRepository(context: Context) {

    private val firestore: FirebaseFirestore? = initFirestore(context)

    val isConfigured: Boolean get() = firestore != null

    private fun initFirestore(context: Context): FirebaseFirestore? {
        if (!FirebaseConfig.isConfigured) return null
        val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (FirebaseConfig.USE_EMULATOR && !debuggable) {
            Log.e(TAG, "Refusing to use the local Firestore emulator in a release build")
            return null
        }
        return try {
            val app = if (FirebaseApp.getApps(context).any { existing -> existing.name == APP_NAME }) {
                FirebaseApp.getInstance(APP_NAME)
            } else {
                FirebaseApp.initializeApp(
                    context,
                    FirebaseOptions.Builder()
                        .setProjectId(FirebaseConfig.projectId)
                        .setApplicationId(FirebaseConfig.applicationId)
                        .setApiKey(FirebaseConfig.apiKey)
                        .build(),
                    APP_NAME
                )
            } ?: return null
            FirebaseFirestore.getInstance(app).also { database ->
                if (FirebaseConfig.USE_EMULATOR) {
                    database.useEmulator(
                        FirebaseConfig.EMULATOR_HOST,
                        FirebaseConfig.EMULATOR_PORT
                    )
                }
            }
        } catch (exception: Exception) {
            Log.e(TAG, "Firestore init failed", exception)
            null
        }
    }

    /** Push one saved record to the shared collection. */
    fun share(item: CommunityItem, onResult: (Result<Unit>) -> Unit) {
        val database = firestore
        if (database == null) {
            onResult(Result.failure(IllegalStateException("Firebase is not configured yet.")))
            return
        }
        val document = database.collection(COLLECTION).document()
        document.set(item.copy(id = document.id))
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { error -> onResult(Result.failure(error)) }
    }

    /**
     * Live feed of the newest shared records. Returns a ListenerRegistration
     * that the ViewModel keeps and removes when the screen goes away.
     */
    fun observeLatest(onResult: (Result<List<CommunityItem>>) -> Unit): ListenerRegistration? {
        val database = firestore ?: return null
        return database.collection(COLLECTION)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(FEED_LIMIT)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onResult(Result.failure(error))
                } else if (snapshot != null) {
                    val items = snapshot.documents.mapNotNull { document ->
                        document.toObject(CommunityItem::class.java)?.copy(id = document.id)
                    }
                    onResult(Result.success(items))
                }
            }
    }

    companion object {
        private const val TAG = "CommunityRepository"
        private const val APP_NAME = "ecotrack-cloud"
        const val COLLECTION = "community_bank"
        private const val FEED_LIMIT = 30L
    }
}
