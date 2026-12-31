package com.example.ecotrack.data

/**
 * Project 1 - the form state of the "Log an action" screen.
 *
 * The three text fields on that screen do NOT keep their own remember{} copies:
 * the draft lives in [com.example.ecotrack.viewmodel.EcoViewModel], so a
 * half-typed entry survives a rotation, or a trip to another tab and back.
 * That is the same "single source of truth" rule the rest of the app follows.
 *
 * @param activity    which challenge is selected ("Save water", "Reuse water", ...)
 * @param litresInput exactly what the user typed, still a String - the number is
 *                    only parsed when we validate or save, so bad input can never crash
 * @param note        optional free text
 */
data class LogDraft(
    val activity: String = EcoChallenges.water.title,
    val litresInput: String = "",
    val note: String = ""
) {
    /** Parsed value, or null when the field is empty or not a number. */
    val litres: Int? get() = litresInput.toIntOrNull()

    /** True only when the draft can be turned into a valid [EcoEntry]. */
    val isValid: Boolean get() = litres?.let { value -> value in 1..MAX_LITRES } == true

    companion object {
        /** Upper bound so a typo like 20000 litres is rejected instead of stored. */
        const val MAX_LITRES = 500
    }
}
