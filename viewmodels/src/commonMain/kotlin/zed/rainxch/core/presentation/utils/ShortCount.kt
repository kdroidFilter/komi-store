package zed.rainxch.core.presentation.utils

import zed.rainxch.core.presentation.texts.Text
import zed.rainxch.core.presentation.texts.Texts

/** "27k", "3M", or null when [count] is short enough to be shown as it is. */
fun shortCount(count: Long): Text? =
    when {
        count >= 1_000_000L -> Text(Texts.count_millions, (count / 1_000_000L).toInt())
        count >= 1000L -> Text(Texts.count_thousands, (count / 1000L).toInt())
        else -> null
    }
