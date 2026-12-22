package ch.benediktkoeppel.nightwatch

fun Int.toHex(): String = "#%06X".format(java.util.Locale.ROOT, this and 0xFFFFFF)

/** Parses RRGGBB with an optional leading #, or returns null. */
fun parseHex(text: String): Int? {
    val digits = text.trim().removePrefix("#")
    if (!digits.matches(Regex("[0-9a-fA-F]{6}"))) return null
    return digits.toInt(16) or (0xFF shl 24)
}
