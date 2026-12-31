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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoProgressBar
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel
import kotlin.math.roundToInt

// ===========================================================
// SCREEN 6 of 7 - DAILY GOAL  (route: "goals")
//
// This is the "data modified on one screen, displayed on
// another" half of the brief, done the other way round from the
// Log screen:
//
//   Goals writes dailyGoalLitres -> Home's progress bar, Stats'
//   percentage and Profile's goal row all change, because they
//   all read the same mutableStateOf property.
//
// The slider itself is local state (rememberSaveable) until SAVE
// is pressed - the draft is not committed to the ViewModel until
// then, so Cancel really cancels.
// ===========================================================
@Composable
fun GoalsScreen(
    viewModel: EcoViewModel,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Lab 5: the saved goal comes from Room (single profile row).
    val entryList by viewModel.entries.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()

    var candidate by rememberSaveable {
        mutableFloatStateOf(viewModel.dailyGoalLitres.toFloat())
    }

    val total = entryList.sumOf { entry -> entry.litres }
    val candidateGoal = candidate.roundToInt()
    val candidateProgress = if (candidateGoal <= 0) {
        0f
    } else {
        (total.toFloat() / candidateGoal.toFloat()).coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Daily goal",
            subtitle = "Change the target here - Home and Statistics follow instantly."
        )

        // ---------- Current target ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "SAVED TARGET",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "${profile.dailyGoalLitres} L per day",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Today: $total L saved, ${(profile.dailyGoalLitres - total).coerceAtLeast(0)} L to go.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // ---------- The editor ----------
        EcoCard {
            Eyebrow("NEW TARGET")

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$candidateGoal L",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "  per day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Slider(
                value = candidate,
                onValueChange = { value -> candidate = value },
                valueRange = EcoViewModel.MIN_GOAL.toFloat()..EcoViewModel.MAX_GOAL.toFloat(),
                // 5 L steps: 5, 10, 15 ... 100
                steps = (EcoViewModel.MAX_GOAL - EcoViewModel.MIN_GOAL) / 5 - 1
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${EcoViewModel.MIN_GOAL} L",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${EcoViewModel.MAX_GOAL} L",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ---------- Live preview of the effect ----------
        EcoCard {
            Eyebrow("IF YOU SAVE THIS TARGET")
            EcoStatRow(label = "Target", value = "$candidateGoal L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Already saved", value = "$total L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(
                label = "Still to go",
                value = "${(candidateGoal - total).coerceAtLeast(0)} L"
            )
            EcoProgressBar(progress = candidateProgress)
            Text(
                text = if (total >= candidateGoal) {
                    "You have already passed this target today."
                } else {
                    "That is ${(candidateProgress * 100).toInt()}% done at the moment."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        EcoCard {
            Eyebrow("WHY A TARGET AT ALL?")
            Text(
                text = "A five minute shower uses about 45 L. Jumping straight to 5 L a " +
                    "day fails within a week, so the app lets you pick a target between " +
                    "${EcoViewModel.MIN_GOAL} and ${EcoViewModel.MAX_GOAL} L and keeps the " +
                    "rest of the numbers honest against it. This is the practical side of " +
                    "SDG 12: responsible consumption starts with a number you can repeat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------- Commit ----------
        EcoPrimaryButton(
            text = "SAVE GOAL",
            onClick = {
                viewModel.setDailyGoal(candidateGoal)
                onSaved()
            },
            modifier = Modifier.fillMaxWidth()
        )
        EcoTonalButton(
            text = "CANCEL",
            onClick = onSaved,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
