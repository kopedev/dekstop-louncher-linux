package id.kope.desktop.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSearchTest {
    private val labels = listOf("Chrome", "Calculator", "Camera", "Files", "Google Chrome")

    @Test
    fun emptyQueryReturnsAll() {
        assertEquals(labels, AppSearch.filter(labels, "   ") { it })
    }

    @Test
    fun prefixMatchesComeBeforeContainsMatches() {
        assertEquals(listOf("Chrome", "Google Chrome"), AppSearch.filter(labels, "chrome") { it })
    }

    @Test
    fun searchIsCaseInsensitiveAndKeepsOrder() {
        assertEquals(listOf("Calculator", "Camera"), AppSearch.filter(labels, "CA") { it })
    }

    @Test
    fun noMatchReturnsEmptyList() {
        assertEquals(emptyList<String>(), AppSearch.filter(labels, "zzz") { it })
    }
}
