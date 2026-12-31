package com.example.ecotrack.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Project 2 - DTOs for the Open-Meteo REST API (https://open-meteo.com).
 *
 * These classes mirror the JSON the API returns. Gson fills them from the field
 * names below; `@SerializedName` maps the API's snake_case names to readable
 * Kotlin property names. Only the fields the app actually shows are declared -
 * Gson simply ignores the rest of the payload.
 */
data class WeatherResponse(
    @SerializedName("current") val current: CurrentWeather?,
    @SerializedName("daily") val daily: DailyForecast?
)

data class CurrentWeather(
    @SerializedName("temperature_2m") val temperatureC: Double?,
    @SerializedName("precipitation") val precipitationMm: Double?,
    @SerializedName("rain") val rainMm: Double?,
    @SerializedName("weather_code") val weatherCode: Int?
)

data class DailyForecast(
    @SerializedName("time") val time: List<String>?,
    @SerializedName("precipitation_sum") val precipitationSum: List<Double>?,
    @SerializedName("precipitation_probability_max") val probabilityMax: List<Double>?,
    @SerializedName("temperature_2m_max") val temperatureMax: List<Double>?
)

/**
 * UI-friendly weather value: the DTOs flattened, with a short piece of advice
 * derived from today's rain. The screens only ever see this model.
 */
data class WeatherInfo(
    val temperatureC: Double,
    val precipitationMm: Double,
    val rainMm: Double,
    val rainTodayMm: Double,
    val rainChanceToday: Int,
    val tempMaxToday: Double,
    val dateToday: String,
    val advice: String
)

/** State of the "Live & Location" screen. */
sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data class Success(
        val info: WeatherInfo,
        val latitude: Double,
        val longitude: Double,
        val source: String
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}
