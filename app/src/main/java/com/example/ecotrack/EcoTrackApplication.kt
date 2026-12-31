package com.example.ecotrack

import android.app.Application
import com.example.ecotrack.data.local.EcoTrackDatabase
import com.example.ecotrack.data.remote.WeatherApi
import com.example.ecotrack.location.LocationProvider
import com.example.ecotrack.repository.CommunityRepository
import com.example.ecotrack.repository.EcoRepository
import com.example.ecotrack.repository.WeatherRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Project 2 - Application class, the manual dependency container.
 *
 * Everything expensive is created ONCE for the whole process:
 *   - Room database + local EcoRepository,
 *   - Retrofit + WeatherRepository (Open-Meteo REST API),
 *   - CommunityRepository (Firebase Firestore),
 *   - LocationProvider (GPS sensor).
 * The ViewModel reaches them all through this object.
 */
class EcoTrackApplication : Application() {

    val database: EcoTrackDatabase by lazy { EcoTrackDatabase.getInstance(this) }

    val repository: EcoRepository by lazy { EcoRepository(database) }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(WeatherApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository(retrofit.create(WeatherApi::class.java))
    }

    val communityRepository: CommunityRepository by lazy { CommunityRepository(this) }

    val locationProvider: LocationProvider by lazy { LocationProvider(this) }
}
