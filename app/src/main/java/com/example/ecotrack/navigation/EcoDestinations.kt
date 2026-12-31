package com.example.ecotrack.navigation

/**
 * Project 1 - every screen of the app has one stable route.
 *
 * Routes stay plain Strings (easy to read out loud in the VSR, easy to change
 * live in the Q&A). The only route that carries data is the detail route, and
 * it carries a single Int - never the whole object.
 *
 *   home            Home menu          (bottom tab 1)
 *   log             Form input         (bottom tab 2)
 *   entries         Summary list       (bottom tab 3)
 *   stats           Calculation        (bottom tab 4)
 *   profile         Profile            (bottom tab 5)
 *   goals           Goal editing       (pushed from Home / Stats)
 *   entry/{entryId} Item detail        (pushed from the list)
 *   weather         GPS + Open-Meteo   (Project 2, pushed from Home)
 *   community       Firestore feed     (Project 2, pushed from Home)
 */
object EcoDestinations {

    // ---- the five bottom navigation tabs ----
    const val HOME = "home"
    const val LOG = "log"
    const val ENTRIES = "entries"
    const val STATS = "stats"
    const val PROFILE = "profile"

    // ---- pushed screens: reachable, but not tabs ----
    const val GOALS = "goals"
    // Project 2 additions
    const val WEATHER = "weather"
    const val COMMUNITY = "community"

    const val ENTRY_ID_ARG = "entryId"
    const val ENTRY_DETAIL = "entry/{$ENTRY_ID_ARG}"

    /** Builds a real, filled-in route: entry/3 */
    fun entryDetail(entryId: Int): String = "entry/$entryId"

    /** The routes that keep the bottom navigation bar visible. */
    val topLevel: List<String> = listOf(HOME, LOG, ENTRIES, STATS, PROFILE)
}
