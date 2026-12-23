package zed.rainxch.core.presentation.utils

actual fun formatDecimal(
    value: Double,
    decimals: Int,
): String = "%.${decimals}f".format(value)
