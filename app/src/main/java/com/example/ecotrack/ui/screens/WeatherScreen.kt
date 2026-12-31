package com.example.ecotrack.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ecotrack.data.remote.WeatherUiState
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel
import java.util.Locale

// ===========================================================
// SCREEN 8 of 9 - LIVE & LOCATION  (route: "weather")
//
// Project 2's sensor + API screen:
//   GPS (LocationManager) -> latitude/longitude
//   Retrofit GET https://api.open-meteo.com/v1/forecast -> JSON -> WeatherInfo
// The forecast is used for the water-saving decision on that day
// (e.g. "it will rain, let the garden get its own water").
// ===========================================================
@Composable
fun WeatherScreen(
    viewModel: EcoViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val weather = viewModel.weatherState

    // System permission dialog. When the user taps Allow, fetch immediately.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { granted -> granted }) {
            viewModel.fetchWeatherFromDevice()
        }
    }

    // Permission already granted? Load once when the screen opens.
    LaunchedEffect(Unit) {
        if (viewModel.hasLocationPermission && weather is WeatherUiState.Idle) {
            viewModel.fetchWeatherFromDevice()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Live & Location",
            subtitle = "GPS sensor + Open-Meteo REST API - live weather for your water-saving plan."
        )

        // ---------- Sensor controls ----------
        EcoCard {
            Eyebrow("HARDWARE SENSOR")
            Text(
                text = "LocationManager gives the device's latitude and longitude. Those two " +
                    "numbers are sent to api.open-meteo.com with Retrofit, and the JSON reply " +
                    "is parsed by Gson into the cards below.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EcoPrimaryButton(
                text = "USE MY LOCATION",
                onClick = {
                    val fine = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val coarse = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (fine || coarse) {
                        viewModel.fetchWeatherFromDevice()
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            EcoTonalButton(
                text = "USE KUALA LUMPUR (FALLBACK)",
                onClick = { viewModel.fetchWeatherForKualaLumpur() },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ---------- Weather result ----------
        when (val state = weather) {
            WeatherUiState.Idle -> EcoCard {
                Eyebrow("LIVE WEATHER")
                Text(
                    text = "Tap USE MY LOCATION to read GPS and fetch the forecast, or use the " +
                        "Kuala Lumpur fallback.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            WeatherUiState.Loading -> EcoCard {
                Eyebrow("LIVE WEATHER")
                Text(
                    text = "Loading the live forecast...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is WeatherUiState.Error -> EcoCard {
                Eyebrow("LIVE WEATHER")
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is WeatherUiState.Success -> {
                val info = state.info

                EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Eyebrow(
                        text = "TODAY AT YOUR LOCATION",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${formatOne(info.temperatureC)} \u00B0C now",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Highest today ${formatOne(info.tempMaxToday)} \u00B0C  \u00B7  ${info.dateToday}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                EcoCard {
                    Eyebrow("RAIN")
                    EcoStatRow(
                        label = "Rain now",
                        value = "${formatOne(info.rainMm)} mm"
                    )
                    EcoStatRow(
                        label = "Rain today (total)",
                        value = "${formatOne(info.rainTodayMm)} mm"
                    )
                    EcoStatRow(
                        label = "Chance of rain",
                        value = "${info.rainChanceToday}%"
                    )
                    EcoStatRow(
                        label = "Coordinates",
                        value = "${formatTwo(state.latitude)}, ${formatTwo(state.longitude)}"
                    )
                    EcoStatRow(label = "Source", value = state.source)
                }

                EcoCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                    Eyebrow(
                        text = "WHAT THIS MEANS FOR WATER",
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = info.advice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // ---------- Demo hint ----------
        EcoCard {
            Eyebrow("FOR THE DEMO")
            Text(
                text = "Emulator with no GPS fix yet? Run:\n" +
                    "adb emu geo fix 101.6869 3.1390\n" +
                    "then tap USE MY LOCATION. The Kuala Lumpur fallback works even without " +
                    "location permission.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatOne(value: Double): String =
    String.format(Locale.ENGLISH, "%.1f", value)

private fun formatTwo(value: Double): String =
    String.format(Locale.ENGLISH, "%.2f", value)
