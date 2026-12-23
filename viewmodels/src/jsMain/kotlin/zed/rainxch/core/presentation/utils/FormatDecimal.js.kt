package zed.rainxch.core.presentation.utils

actual fun formatDecimal(
    value: Double,
    decimals: Int,
): String = value.asDynamic().toLocaleString(undefined, options(decimals)).unsafeCast<String>()

private fun options(decimals: Int): dynamic {
    val options = js("({})")
    options.minimumFractionDigits = decimals
    options.maximumFractionDigits = decimals
    return options
}
