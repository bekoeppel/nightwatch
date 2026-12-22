package ch.benediktkoeppel.nightwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HexTest {
    @Test
    fun roundTrips() {
        assertEquals("#FF0000", parseHex("#ff0000")!!.toHex())
        assertEquals("#00080A", parseHex("00080A")!!.toHex())
    }

    @Test
    fun rejectsInvalidInput() {
        listOf("", "#", "#FFF", "#GG0000", "#FF00000", "-F0000").forEach { assertNull(it, parseHex(it)) }
    }
}
