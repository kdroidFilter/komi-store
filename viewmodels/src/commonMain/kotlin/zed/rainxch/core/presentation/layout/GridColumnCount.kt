package zed.rainxch.core.presentation.layout

import kotlin.math.ceil

private const val MAX_COLUMNS = 16
private const val MIN_POSITIVE = 1e-3f

/** The space between the cards of a grid, in dp. */
const val CARD_SPACING = 10f

/** The columns of a grid whose cards never get wider than [maxCardWidthDp]. */
fun gridColumnCount(
    contentWidthDp: Float,
    maxCardWidthDp: Float,
    spacingDp: Float = CARD_SPACING,
): Int {
    if (!contentWidthDp.isFinite() || contentWidthDp <= 0f) return 1
    if (!maxCardWidthDp.isFinite() || maxCardWidthDp <= 0f) return 1
    if (!spacingDp.isFinite()) return 1
    val denom = (maxCardWidthDp + spacingDp).coerceAtLeast(MIN_POSITIVE)
    val raw = ceil((contentWidthDp - spacingDp) / denom).toInt()
    return raw.coerceIn(1, MAX_COLUMNS)
}
