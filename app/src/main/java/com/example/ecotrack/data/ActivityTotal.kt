package com.example.ecotrack.data

/**
 * Project 1 - one row of the "where did my litres come from" breakdown.
 *
 * It is derived from the entry list, never stored: the ViewModel recomputes it
 * every time [com.example.ecotrack.viewmodel.EcoViewModel.entries] changes, so
 * the numbers on the Statistics screen can never disagree with the list.
 */
data class ActivityTotal(
    val activity: String,
    val emoji: String,
    val litres: Int,
    val entries: Int
) {
    /** 0f..1f share of the grand total, used to draw the bar. */
    fun fractionOf(total: Int): Float =
        if (total <= 0) 0f else (litres.toFloat() / total.toFloat()).coerceIn(0f, 1f)
}
