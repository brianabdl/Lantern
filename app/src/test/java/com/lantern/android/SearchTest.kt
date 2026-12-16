package com.lantern.android

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTest {

    private fun app(label: String) = AppEntry(label, "pkg.${label.lowercase().replace(" ", "")}", "Main")

    // Alphabetical, as AppRepository.loadApps returns them.
    private val apps = listOf("Gmail", "Google Maps", "Maps", "Messages", "Plasma").map(::app)

    private fun ranked(query: String, launches: Map<String, Int> = emptyMap()) =
        rankMatches(apps, query, launches).map { it.label }

    @Test
    fun labelPrefixBeatsWordPrefixBeatsSubstring() {
        assertEquals(listOf("Maps", "Google Maps", "Gmail", "Plasma"), ranked("ma"))
    }

    @Test
    fun launchCountBreaksTiesWithinATier() {
        val launches = mapOf(app("Messages").key to 5, app("Maps").key to 2)
        assertEquals(listOf("Messages", "Maps", "Google Maps", "Gmail", "Plasma"), ranked("m", launches))
    }

    @Test
    fun launchCountNeverBeatsABetterTier() {
        val launches = mapOf(app("Plasma").key to 100)
        assertEquals("Maps", ranked("ma", launches).first())
    }

    @Test
    fun caseInsensitiveAndEmptyQueryKeepsOrder() {
        assertEquals(listOf("Google Maps"), ranked("GOOG"))
        assertEquals(apps.map { it.label }, ranked(""))
    }
}
