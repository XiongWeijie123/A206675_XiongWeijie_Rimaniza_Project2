package com.example.ecotrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.ui.components.EcoActivityBar
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoProgressBar
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel
import java.util.Locale

// ===========================================================
// SCREEN 5 of 7 - STATISTICS  (route: "stats")
//
// The "Calculation / Processing" screen. It stores nothing: every
// number below is computed from EcoViewModel.entries when the
// screen is drawn, which is why it can never disagree with the
// list or with Home.
// ===========================================================
@Composable
fun StatsScreen(
    viewModel: EcoViewModel,
    onOpenGoals: () -> Unit,
    onOpenHistory: () -> Unit,
    onLogAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Lab 5: collect the Room-backed StateFlows so this screen recomposes
    // whenever the database changes.
    val entryList by viewModel.entries.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val total = entryList.sumOf { entry -> entry.litres }
    val goal = profile.dailyGoalLitres
    val entries = entryList.size
    val breakdown = viewModel.activityTotals

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Statistics",
            subtitle = "Calculated from the same list every other screen shows."
        )

        // ---------- Headline numbers ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "TOTAL SAVED",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "$total L",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "= ${cubicMetres(total)} m3 of tap water not heated",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            EcoProgressBar(progress = viewModel.progress)

            Text(
                text = "${(viewModel.progress * 100).toInt()}% of the $goal L daily goal" +
                    if (viewModel.goalReached) " - reached!" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        EcoCard {
            Eyebrow("THE MATHS")
            EcoStatRow(label = "Entries logged", value = "$entries")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Total litres", value = "$total L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Average per entry", value = "${viewModel.averageLitres} L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(
                label = "30-day total at this pace",
                value = "${total * 30} L"
            )
        }

        // ---------- Derived environmental impact ----------
        EcoCard {
            Eyebrow("CO2 AVOIDED (ESTIMATE)")
            Text(
                text = "${viewModel.co2GramsSaved} g  =  ${gramToKilogram(viewModel.co2GramsSaved)} kg",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = EcoViewModel.CO2_NOTE,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "The assumption is written here on purpose: a number you cannot " +
                    "explain is not evidence.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------- Breakdown ----------
        EcoCard {
            Eyebrow("WHERE THE LITRES CAME FROM")

            if (breakdown.isEmpty()) {
                Text(
                    text = "No entries yet, so there is nothing to break down.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                breakdown.forEach { row ->
                    EcoActivityBar(
                        label = "${row.emoji}  ${row.activity}  (${row.entries})",
                        valueLabel = "${row.litres} L",
                        fraction = row.fractionOf(total)
                    )
                }
            }
        }

        // ---------- Buttons ----------
        EcoPrimaryButton(
            text = "CHANGE DAILY GOAL",
            onClick = onOpenGoals,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoTonalButton(
                text = "VIEW HISTORY",
                onClick = onOpenHistory,
                modifier = Modifier.weight(1f)
            )
            EcoTonalButton(
                text = "LOG AN ACTION",
                onClick = onLogAction,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** 1000 L = 1 m3, three decimals so 22 L reads 0.022 and not 0.02. */
private fun cubicMetres(litres: Int): String =
    String.format(Locale.ENGLISH, "%.3f", litres / 1000.0)

private fun gramToKilogram(grams: Int): String =
    String.format(Locale.ENGLISH, "%.1f", grams / 1000.0)
