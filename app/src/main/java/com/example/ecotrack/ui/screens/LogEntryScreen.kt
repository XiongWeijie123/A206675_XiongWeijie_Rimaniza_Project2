package com.example.ecotrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.data.EcoChallenges
import com.example.ecotrack.data.LogDraft
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoChoiceRow
import com.example.ecotrack.ui.components.EcoField
import com.example.ecotrack.ui.components.EcoFilterChip
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoProgressBar
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 2 of 7 - LOG AN ACTION  (route: "log")
//
// This is the "Form Input" screen from the brief. It is the only
// screen that CREATES data.
//
// Every field is bound straight to viewModel.draft, so the text
// is not owned by a TextField: leave the screen mid-typing, come
// back, and the half-typed entry is still there. On SAVE the
// ViewModel appends a new EcoEntry to the shared list and the
// caller navigates to the list, where the new item is already
// on screen.
// ===========================================================
@Composable
fun LogEntryScreen(
    viewModel: EcoViewModel,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Lab 5: numbers come from Room; collect so the preview recomposes.
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val draft = viewModel.draft
    val total = entries.sumOf { entry -> entry.litres }
    val goal = profile.dailyGoalLitres
    val projected = total + (draft.litres ?: 0)

    // A reason to complain, if there is one: either the ViewModel rejected
    // the last save, or the user has typed something that is not a number.
    val problem: String? = viewModel.draftError ?: when {
        draft.litresInput.isEmpty() -> null
        !draft.isValid -> "Enter a number between 1 and ${LogDraft.MAX_LITRES}."
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Log an action",
            subtitle = "Form input - saving here updates every other screen."
        )

        // ---------- 1. Activity ----------
        EcoCard {
            Eyebrow("1. WHAT DID YOU DO?")

            EcoChallenges.all.forEach { challenge ->
                EcoChoiceRow(
                    emoji = challenge.emoji,
                    title = challenge.title,
                    hint = challenge.hint,
                    selected = draft.activity == challenge.title,
                    onClick = { viewModel.selectActivity(challenge.title) }
                )
            }
        }

        // ---------- 2. Litres + note ----------
        EcoCard {
            Eyebrow("2. HOW MUCH DID YOU SAVE?")

            EcoField(
                value = draft.litresInput,
                onValueChange = { input -> viewModel.updateLitresInput(input) },
                label = "Litres saved",
                keyboardType = KeyboardType.Number
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 20).forEach { amount ->
                    EcoFilterChip(
                        label = "+$amount L",
                        selected = draft.litresInput == "$amount",
                        onClick = { viewModel.updateLitresInput("$amount") }
                    )
                }
            }

            EcoField(
                value = draft.note,
                onValueChange = { note -> viewModel.updateNote(note) },
                label = "Note (optional, max ${EcoViewModel.MAX_NOTE_LENGTH} characters)",
                singleLine = false,
                keyboardType = KeyboardType.Text
            )

            if (problem != null) {
                Text(
                    text = problem,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(
                    text = "The field only accepts digits, so the number can never break " +
                        "the calculation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ---------- 3. Live preview (a calculation before saving) ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "3. PREVIEW",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            EcoStatRow(label = "Today so far", value = "$total L")
            EcoStatRow(label = "After saving", value = "$projected L")
            EcoStatRow(label = "Daily goal", value = "$goal L")

            EcoProgressBar(
                progress = if (goal <= 0) 0f else projected.toFloat() / goal.toFloat()
            )

            Text(
                text = if (projected >= goal) {
                    "Saving this entry reaches today's goal."
                } else {
                    "Saving this entry leaves ${(goal - projected).coerceAtLeast(0)} L to go."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // ---------- 4. Commit or clear ----------
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoPrimaryButton(
                text = "SAVE ENTRY",
                onClick = {
                    // Only navigate when the ViewModel really accepted the entry.
                    if (viewModel.saveDraft()) onOpenHistory()
                },
                modifier = Modifier.weight(1f),
                enabled = draft.isValid
            )
            EcoTonalButton(
                text = "CLEAR",
                onClick = { viewModel.clearDraft() },
                modifier = Modifier.weight(1f)
            )
        }

        EcoTonalButton(
            text = "OPEN MY HISTORY",
            onClick = onOpenHistory,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
