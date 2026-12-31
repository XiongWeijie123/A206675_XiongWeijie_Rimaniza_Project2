package com.example.ecotrack.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Project 2 - Retrofit interface for the Open-Meteo forecast endpoint.
 *
 * Retrofit turns this interface into code at runtime: the annotations describe
 * ONE HTTP request, and calling `getForecast(...)` from a coroutine performs
 * the GET on a background thread and returns the parsed [WeatherResponse].
 *
 * Open-Meteo is free and needs no API key:
 *   https://api.open-meteo.com/v1/forecast?latitude=...&longitude=...
 */
interface WeatherApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String,
        @Query("daily") daily: String,
        @Query("timezone") timezone: String,
        @Query("forecast_days") forecastDays: Int
    ): WeatherResponse

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val CURRENT_FIELDS = "temperature_2m,precipitation,rain,weather_code"
        const val DAILY_FIELDS = "precipitation_sum,precipitation_probability_max,temperature_2m_max"
    }
}
