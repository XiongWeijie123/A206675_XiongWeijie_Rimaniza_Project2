package com.example.ecotrack.data.cloud

/**
 * Project 2 - one record in the shared Firestore collection
 * `community_bank`: a water saving that the user chose to share.
 *
 * Firestore stores documents as maps; `toObject(CommunityItem::class.java)`
 * needs a no-argument constructor and public properties - a data class where
 * every field has a default satisfies both.
 */
data class CommunityItem(
    val id: String = "",
    val contributor: String = "",
    val activity: String = "",
    val litres: Int = 0,
    val note: String = "",
    val dateLabel: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = 0L
)
