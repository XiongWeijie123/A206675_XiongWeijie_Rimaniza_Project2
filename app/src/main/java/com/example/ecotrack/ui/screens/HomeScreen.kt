package com.example.ecotrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoEntryCard
import com.example.ecotrack.ui.components.EcoMenuCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoProgressBar
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 1 of 9 - HOME MENU  (route: "home")
//
// In Lab 4 this screen also held the log form. Project 1 turns
// Home into a pure dashboard + menu: it only READS the shared
// ViewModel and routes the user to the screen that owns each
// job. That is why the numbers here change the moment a litre
// is saved on the Log screen.
// ===========================================================
@Composable
fun HomeScreen(
    viewModel: EcoViewModel,
    onLogAction: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenCommunity: () -> Unit,
    onEntryClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Lab 5: collect the Room-backed StateFlows. Compose recomposes this screen
    // whenever the database changes, so the numbers below stay in sync.
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val total = entries.sumOf { entry -> entry.litres }
    val goal = profile.dailyGoalLitres
    val entryCount = entries.size
    val recent = entries.takeLast(RECENT_LIMIT).asReversed()
    val displayName = profile.name.ifBlank { "Eco friend" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Hi $displayName",
            subtitle = "EcoTrack - SDG 12, Responsible Consumption"
        )

        // ---------- Today at a glance ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "TODAY'S PROGRESS",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$total",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = " / $goal L",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            EcoProgressBar(progress = viewModel.progress)

            Text(
                text = when {
                    entryCount == 0 ->
                        "No entries yet - start with one action on the Log screen."
                    viewModel.goalReached ->
                        "Goal reached! $entryCount action(s) logged today."
                    else ->
                        "${viewModel.remainingLitres} L to go - $entryCount action(s) logged."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            EcoPrimaryButton(
                text = "LOG AN ECO ACTION",
                onClick = onLogAction,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ---------- The menu: one card per destination ----------
        Eyebrow("WHERE TO NEXT?")

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoMenuCard(
                emoji = "\uD83D\uDCA7",
                title = "Log an action",
                subtitle = "Add litres to today's log",
                onClick = onLogAction,
                modifier = Modifier.weight(1f)
            )
            EcoMenuCard(
                emoji = "\uD83D\uDCCB",
                title = "My history",
                subtitle = if (entryCount == 1) "1 entry saved" else "$entryCount entries saved",
                onClick = onOpenHistory,
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoMenuCard(
                emoji = "\uD83D\uDCCA",
                title = "Statistics",
                subtitle = "Totals, CO2 and breakdown",
                onClick = onOpenStats,
                modifier = Modifier.weight(1f)
            )
            EcoMenuCard(
                emoji = "\uD83C\uDFAF",
                title = "Daily goal",
                subtitle = "Target: $goal L per day",
                onClick = onOpenGoals,
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoMenuCard(
                emoji = "\uD83C\uDF26\uFE0F",
                title = "Live weather",
                subtitle = "GPS + Open-Meteo API",
                onClick = onOpenWeather,
                modifier = Modifier.weight(1f)
            )
            EcoMenuCard(
                emoji = "\uD83E\uDD1D",
                title = "Community bank",
                subtitle = "Firestore shared feed",
                onClick = onOpenCommunity,
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoMenuCard(
                emoji = "\uD83D\uDC64",
                title = "Profile",
                subtitle = "Name, badge and reset",
                onClick = onOpenProfile,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        // ---------- Recent entries ----------
        Eyebrow("RECENT ENTRIES")

        if (recent.isEmpty()) {
            EcoCard {
                Text(
                    text = "Nothing here yet. Your first entry appears here the moment " +
                        "you save it on the Log screen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            recent.forEach { entry ->
                EcoEntryCard(
                    entry = entry,
                    onClick = { onEntryClick(entry.id) }
                )
            }
        }

        EcoCard {
            EcoStatRow(label = "Total saved", value = "$total L")
            EcoStatRow(label = "Average per entry", value = "${viewModel.averageLitres} L")
            EcoTonalButton(
                text = if (entryCount > recent.size) {
                    "VIEW ALL $entryCount ENTRIES"
                } else {
                    "OPEN MY HISTORY"
                },
                onClick = onOpenHistory,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ---------- Why this app exists ----------
        EcoCard {
            Eyebrow("WHY THIS MATTERS")
            Text(
                text = "Malaysia's domestic water use is roughly 200 litres per person per " +
                    "day, yet a single shower or laundry load is invisible on the bill. " +
                    "EcoTrack turns each saving into a number you can see, which is the " +
                    "behaviour-change half of SDG 12 (responsible consumption).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** How many entries the Home screen previews before sending the user to History. */
private const val RECENT_LIMIT = 3
