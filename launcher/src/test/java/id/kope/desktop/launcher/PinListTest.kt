package id.kope.desktop.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class PinListTest {
    @Test
    fun encodeDecodeRoundTrip() {
        val keys = listOf("a.b/.Main", "c.d/.Home")
        assertEquals(keys, PinList.decode(PinList.encode(keys)))
    }

    @Test
    fun decodeNullOrEmptyGivesEmptyList() {
        assertEquals(emptyList<String>(), PinList.decode(null))
        assertEquals(emptyList<String>(), PinList.decode(""))
    }

    @Test
    fun defaultsFollowPreferredOrder() {
        val installed = listOf("a.app/.A", "com.android.settings/.S", "com.android.chrome/.C", "z.app/.Z")
        val result = PinList.defaults(
            installed,
            preferred = listOf("com.android.chrome", "com.android.settings"),
            max = 8,
            minimum = 2,
        )
        assertEquals(listOf("com.android.chrome/.C", "com.android.settings/.S"), result)
    }

    @Test
    fun defaultsTopUpWhenFewPreferredAreInstalled() {
        val installed = listOf("a/.A", "b/.B", "c/.C", "d/.D")
        val result = PinList.defaults(installed, preferred = listOf("x.y"), max = 8, minimum = 3)
        assertEquals(listOf("a/.A", "b/.B", "c/.C"), result)
    }

    @Test
    fun defaultsRespectMax() {
        val installed = (1..20).map { "p$it/.A" }
        assertEquals(5, PinList.defaults(installed, preferred = emptyList(), max = 5, minimum = 10).size)
    }
}
