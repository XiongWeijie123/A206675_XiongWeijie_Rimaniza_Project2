package com.example.ecotrack.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoEntryCard
import com.example.ecotrack.ui.components.EcoFilterChip
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 3 of 7 - MY HISTORY  (route: "entries")
//
// The "Summary List" screen. It reads the shared list, and adds
// ONLY one piece of local state: which filter chip is selected.
// That filter is pure UI state - it belongs here, not in the
// ViewModel, because it means nothing to the other screens.
// ===========================================================
@Composable
fun EntriesScreen(
    viewModel: EcoViewModel,
    onEntryClick: (Int) -> Unit,
    onLogAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Lab 5: the list now comes from Room via the ViewModel's StateFlow.
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val total = viewModel.totalLitres

    // rememberSaveable so the chosen filter also survives rotation.
    var selectedFilter by rememberSaveable { mutableStateOf(ALL_FILTER) }

    // One chip per activity that is actually present, newest list first.
    val filters = listOf(ALL_FILTER) + entries
        .map { entry -> entry.activity }
        .distinct()

    // If a filter's last entry was deleted, fall back to "All" instead of
    // showing an empty list with no explanation.
    val activeFilter = if (selectedFilter in filters) selectedFilter else ALL_FILTER

    val visible = if (activeFilter == ALL_FILTER) {
        entries
    } else {
        entries.filter { entry -> entry.activity == activeFilter }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "My history",
                subtitle = "Summary list - every saved item comes from Room through the ViewModel."
            )
        }

        // ---------- Summary ----------
        item {
            EcoCard {
                EcoStatRow(label = "Entries", value = "${entries.size}")
                EcoStatRow(label = "Total saved", value = "$total L")
                EcoStatRow(label = "Average per entry", value = "${viewModel.averageLitres} L")
            }
        }

        if (entries.isEmpty()) {
            item {
                EcoCard {
                    Eyebrow("NOTHING LOGGED YET")
                    Text(
                        text = "No rows are stored yet. Save one action on the Log screen: " +
                            "Room inserts it and the Flow emits a new list, so it appears " +
                            "here immediately without a manual refresh.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EcoPrimaryButton(
                        text = "LOG AN ECO ACTION",
                        onClick = onLogAction,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return@LazyColumn
        }

        // ---------- Filter chips ----------
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    EcoFilterChip(
                        label = if (filter == ALL_FILTER) {
                            "All (${entries.size})"
                        } else {
                            filter
                        },
                        selected = filter == activeFilter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }
        }

        item {
            Text(
                text = if (activeFilter == ALL_FILTER) {
                    "${visible.size} entr${if (visible.size == 1) "y" else "ies"} - newest first. Tap a card for its detail screen."
                } else {
                    "${visible.size} ${activeFilter.lowercase()} entr${if (visible.size == 1) "y" else "ies"} - tap a card for its detail screen."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------- The list itself ----------
        items(items = visible.asReversed(), key = { entry -> entry.id }) { entry ->
            EcoEntryCard(entry = entry, onClick = { onEntryClick(entry.id) })
        }
    }
}

private const val ALL_FILTER = "All"
