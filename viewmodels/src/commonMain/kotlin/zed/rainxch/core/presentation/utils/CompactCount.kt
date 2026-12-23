package zed.rainxch.core.presentation.utils

import kotlin.math.roundToInt

/** 950, 1.2k, 48k, 3.4M: one decimal under ten thousand and under ten million. */
fun compactCount(n: Int): String =
    when {
        n >= 1_000_000 -> shorten(n / 1_000_000.0, n >= 10_000_000) + "M"
        n >= 1_000 -> shorten(n / 1_000.0, n >= 10_000) + "k"
        else -> n.toString()
    }

private fun shorten(
    value: Double,
    zeroDecimals: Boolean,
): String {
    if (zeroDecimals) return value.roundToInt().toString()
    val tenths = (value * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}
