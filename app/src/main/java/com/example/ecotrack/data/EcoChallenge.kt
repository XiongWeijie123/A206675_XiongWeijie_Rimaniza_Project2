package com.example.ecotrack.data

/**
 * The three daily challenges shown on the Home screen and on the Goals screen.
 * Keeping them as data (instead of hard-coded Composables) means both screens
 * render the same list and can never drift apart.
 */
data class EcoChallenge(
    val title: String,
    val emoji: String,
    val hint: String
)

object EcoChallenges {
    val water = EcoChallenge(
        title = "Save water",
        emoji = "\uD83D\uDCA7",
        hint = "Shorten your shower by two minutes"
    )

    val reuse = EcoChallenge(
        title = "Reuse water",
        emoji = "\uD83D\uDEB0",
        hint = "Water the plants with rinse water"
    )

    val laundry = EcoChallenge(
        title = "Full laundry load",
        emoji = "\uD83E\uDDFA",
        hint = "Wash a full load, not a half one"
    )

    val all: List<EcoChallenge> = listOf(water, reuse, laundry)
}
