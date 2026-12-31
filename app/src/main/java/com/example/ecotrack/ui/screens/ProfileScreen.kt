package com.example.ecotrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoField
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 7 of 9 - PROFILE  (route: "profile")
//
// Two more writers of shared state live here:
//   SAVE NAME  -> viewModel.updateTrackerName()  (Home greets it)
//   RESET ALL  -> viewModel.clearAll()           (every screen empties)
//
// It is also where the submission details are visible on screen,
// which the VSR requires: project name, matric number, course.
// ===========================================================
@Composable
fun ProfileScreen(
    viewModel: EcoViewModel,
    modifier: Modifier = Modifier
) {
    // Lab 5: entries + profile come from Room via StateFlow.
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()

    var nameInput by rememberSaveable { mutableStateOf(viewModel.trackerName) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    // When Room finishes loading the saved profile, mirror the name into the field.
    LaunchedEffect(profile.name) { nameInput = profile.name }

    val displayName = profile.name.ifBlank { "Eco friend" }
    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "E"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Profile",
            subtitle = "A206675 Xiong Weijie | TM2213 Mobile Application Programming"
        )

        // ---------- Identity ----------
        EcoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = viewModel.badge,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            EcoField(
                value = nameInput,
                onValueChange = { input -> nameInput = input },
                label = "Your name (shown on Home)"
            )
            EcoPrimaryButton(
                text = "SAVE NAME",
                onClick = { viewModel.updateTrackerName(nameInput) },
                enabled = nameInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ---------- Numbers ----------
        EcoCard {
            Eyebrow("YOUR NUMBERS")
            EcoStatRow(label = "Entries logged", value = "${viewModel.entryCount}")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Total water saved", value = "${viewModel.totalLitres} L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Average per entry", value = "${viewModel.averageLitres} L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Daily goal", value = "${viewModel.dailyGoalLitres} L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "CO2 avoided (est.)", value = "${viewModel.co2GramsSaved} g")
        }

        // ---------- Submission details ----------
        EcoCard {
            Eyebrow("SUBMISSION")
            EcoStatRow(
                label = "Project",
                value = "A206675_XiongWeijie_Rimaniza_Project2"
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Matric no.", value = "A206675")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Name", value = "Xiong Weijie")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Instructor", value = "Rimaniza")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "SDG", value = "12 - Responsible Consumption")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Storage", value = "Room (offline) + Firestore (cloud)")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Features", value = "Room · Firestore · Retrofit · GPS")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Screens", value = "9 (minimum 7)")
        }

        // ---------- Why the numbers survive ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "WHY THIS DATA SURVIVES",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Entries and profile settings are read from Room (ecotrack.db) and " +
                    "exposed as StateFlow. Rotate the device or fully close the app: the " +
                    "same rows are read back, so the name, goal and every litre stay visible.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // ---------- Danger zone ----------
        EcoCard {
            Eyebrow("RESET")
            Text(
                text = "Clears every entry and the saved form draft. The name and the daily " +
                    "goal are kept, so the app returns to a clean log rather than a clean " +
                    "identity.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            EcoTonalButton(
                text = "RESET ALL ENTRIES",
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(text = "Reset all entries?") },
            text = {
                Text(
                    text = "This removes all ${entries.size} entries from the Room database. " +
                        "It cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAll()
                        showResetDialog = false
                    }
                ) {
                    Text(text = "RESET")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(text = "CANCEL")
                }
            }
        )
    }
}
