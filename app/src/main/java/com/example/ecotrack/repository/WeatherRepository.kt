package com.example.ecotrack.repository

import com.example.ecotrack.data.remote.WeatherApi
import com.example.ecotrack.data.remote.WeatherInfo

/**
 * Project 2 - Repository for live weather data.
 *
 * The ViewModel calls [forecast]; this class calls the Retrofit interface and
 * maps the DTOs to a [WeatherInfo]. `runCatching` turns network errors (no
 * internet, timeout, malformed JSON) into a Result.failure instead of a crash.
 */
class WeatherRepository(private val api: WeatherApi) {

    suspend fun forecast(latitude: Double, longitude: Double): Result<WeatherInfo> = runCatching {
        val response = api.getForecast(
            latitude = latitude,
            longitude = longitude,
            current = WeatherApi.CURRENT_FIELDS,
            daily = WeatherApi.DAILY_FIELDS,
            timezone = "auto",
            forecastDays = 1
        )

        val current = response.current ?: error("The API returned no current weather.")
        val daily = response.daily

        val rainTodayMm = daily?.precipitationSum?.firstOrNull() ?: 0.0
        val rainChance = daily?.probabilityMax?.firstOrNull()?.toInt() ?: 0
        val tempMax = daily?.temperatureMax?.firstOrNull() ?: current.temperatureC ?: 0.0
        val date = daily?.time?.firstOrNull() ?: ""
        val rainNow = current.rainMm ?: 0.0

        WeatherInfo(
            temperatureC = current.temperatureC ?: 0.0,
            precipitationMm = current.precipitationMm ?: 0.0,
            rainMm = rainNow,
            rainTodayMm = rainTodayMm,
            rainChanceToday = rainChance,
            tempMaxToday = tempMax,
            dateToday = date,
            advice = adviceFor(rainTodayMm, rainChance, rainNow)
        )
    }

    private fun adviceFor(rainTodayMm: Double, rainChance: Int, rainNowMm: Double): String = when {
        rainNowMm > 0.0 ->
            "It is raining now - a good day to reuse rinse water indoors."
        rainTodayMm >= 1.0 || rainChance >= 60 ->
            "Rain is expected today - let the garden get its own water and skip watering."
        else ->
            "A dry day ahead - a shorter shower is an easy way to stay under your goal."
    }
}
