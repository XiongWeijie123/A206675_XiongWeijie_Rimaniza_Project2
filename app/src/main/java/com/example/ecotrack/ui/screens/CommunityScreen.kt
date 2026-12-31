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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.data.cloud.CommunityItem
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 9 of 9 - COMMUNITY WATER BANK  (route: "community")
//
// Project 2's cloud screen: the shared half of the app.
//   - SHARE MY LATEST ENTRY -> Firestore collection `community_bank`
//   - the feed below is a live SnapshotListener on that collection,
//     so the new record appears here (and on every other phone) at once.
//
// Firestore is configured in data/cloud/FirebaseConfig.kt. Until the
// three values are filled in, the screen explains what is missing
// instead of crashing.
// ===========================================================
@Composable
fun CommunityScreen(
    viewModel: EcoViewModel,
    modifier: Modifier = Modifier
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val latest = entries.lastOrNull()

    val configured = viewModel.communityConfigured
    val items = viewModel.communityItems
    val message = viewModel.communityMessage
    val loading = viewModel.communityLoading

    // Start the Firestore SnapshotListener once when the screen opens.
    LaunchedEffect(Unit) { viewModel.startCommunityFeed() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Community Water Bank",
            subtitle = "Firestore shared data - one phone writes, every phone sees it live."
        )

        if (!configured) {
            EcoCard {
                Eyebrow("CLOUD NOT CONFIGURED YET")
                Text(
                    text = "The local (Room) half of the app works without Firebase. To turn " +
                        "the cloud on:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "1. Create a Firebase project and an Android app for " +
                        "com.example.ecotrack.\n" +
                        "2. Copy projectId, appId and apiKey into " +
                        "data/cloud/FirebaseConfig.kt.\n" +
                        "3. Create a Firestore database (test mode), then rebuild.\n" +
                        "See README section 'Firebase'.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return@Column
        }

        // ---------- Shared totals ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "SHARED TOTAL",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "${items.sumOf { item -> item.litres }} L",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "${items.size} shared record(s) from the community",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // ---------- Share the newest local entry ----------
        EcoCard {
            Eyebrow("SHARE MY SAVING")
            Text(
                text = if (latest == null) {
                    "No local entry yet - save one on the Log screen first."
                } else {
                    "Latest entry: ${latest.activity} - ${latest.litres} L (${latest.dateLabel})"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            EcoPrimaryButton(
                text = "SHARE TO COMMUNITY BANK",
                onClick = { viewModel.shareLatestEntry() },
                enabled = latest != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (message != null) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ---------- Live feed ----------
        Eyebrow("LATEST SHARED SAVINGS")

        if (loading && items.isEmpty()) {
            EcoCard {
                Text(
                    text = "Loading the community feed...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (items.isEmpty()) {
            EcoCard {
                Text(
                    text = "No community records yet. Be the first to share.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items.forEach { item -> CommunityCard(item = item) }
        }
    }
}

@Composable
private fun CommunityCard(item: CommunityItem) {
    EcoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = item.contributor.ifBlank { "Eco friend" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${item.litres} L",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        EcoStatRow(
            label = item.activity.ifBlank { "Water saving" },
            value = item.dateLabel.ifBlank { "today" }
        )
        if (item.note.isNotBlank()) {
            Text(
                text = "\u201C${item.note}\u201D",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
