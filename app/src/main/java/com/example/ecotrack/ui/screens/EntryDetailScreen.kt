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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ecotrack.data.EcoEntry
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 4 of 7 - ENTRY DETAIL  (route: "entry/{entryId}")
//
// The "Item detail" screen. The route carries ONE Int. The
// NavHost reads it, asks EcoViewModel for the matching object,
// and passes the object down - so this screen never keeps a copy
// of the data.
//
// Deleting here is the reverse direction of the same flow: the
// ViewModel drops the entry, which updates the list, the totals
// and the Home screen before this screen even closes.
// ===========================================================
@Composable
fun EntryDetailScreen(
    entry: EcoEntry?,
    entryId: Int,
    todayTotalLitres: Int,
    onBack: () -> Unit,
    onDelete: (Int) -> Unit,
    onLogAnother: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (entry == null) {
            SectionHeader(
                title = "Entry #$entryId",
                subtitle = "This entry is no longer in the ViewModel."
            )
            EcoCard {
                Eyebrow("NOT FOUND")
                Text(
                    text = "The route still says entry/$entryId, but entryById($entryId) " +
                        "returned null - it was deleted on another screen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                EcoTonalButton(
                    text = "BACK TO HISTORY",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            return@Column
        }

        SectionHeader(
            title = entry.activity,
            subtitle = "Logged on ${entry.dateLabel}"
        )

        // ---------- What was logged ----------
        EcoCard {
            Eyebrow("THIS ENTRY")
            EcoStatRow(label = "Activity", value = entry.activity)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Water saved", value = "${entry.litres} L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Note", value = entry.note.ifBlank { "No note added" })
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Entry id", value = "#${entry.id}")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(
                label = "CO2 avoided (est.)",
                value = "${(entry.litres * EcoViewModel.GRAMS_OF_CO2_PER_LITRE).toInt()} g"
            )
        }

        // ---------- Where the data came from ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "HOW THIS SCREEN GOT THE DATA",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Route: entry/${entry.id}\n\n" +
                    "The NavHost read the id from the navigation arguments, then looked " +
                    "up the matching Room row through EcoViewModel. Every field above " +
                    "comes from that stored row - which is also why deleting it changes " +
                    "the Flow-backed totals on the other screens.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(
                text = "Share of today's total: ${sharePercent(entry.litres, todayTotalLitres)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // ---------- Actions ----------
        EcoPrimaryButton(
            text = "LOG ANOTHER ACTION",
            onClick = onLogAnother,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoTonalButton(
                text = "BACK",
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )
            EcoTonalButton(
                text = "DELETE ENTRY",
                onClick = { onDelete(entry.id) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** Integer percentage, guarding against a zero total. */
private fun sharePercent(litres: Int, total: Int): String =
    if (total <= 0) "0%" else "${(litres * 100) / total}%"
