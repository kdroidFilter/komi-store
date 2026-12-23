package zed.rainxch.core.presentation.utils

import androidx.compose.runtime.Composable
import zed.rainxch.core.presentation.texts.stringResource

@Composable
fun formatCount(count: Int): String = formatCount(count.toLong())

@Composable
fun formatCount(count: Long): String = shortCount(count)?.let { stringResource(it) } ?: count.toString()

fun formatCompactCount(count: Long): String =
    when {
        count >= 1_000_000L -> "${trimTrailingZero(count / 100_000L / 10.0)}M"
        count >= 1_000L -> "${trimTrailingZero(count / 100L / 10.0)}k"
        else -> count.toString()
    }

fun formatCompactCount(count: Int): String = formatCompactCount(count.toLong())

private fun trimTrailingZero(value: Double): String {
    val text = value.toString()
    return if (text.endsWith(".0")) text.dropLast(2) else text
}
