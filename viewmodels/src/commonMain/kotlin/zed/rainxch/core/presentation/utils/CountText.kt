package zed.rainxch.core.presentation.utils

import zed.rainxch.core.presentation.texts.Text
import zed.rainxch.core.presentation.texts.Texts

/** A count in whole thousands or millions; null under a thousand, where it is written as it is. */
fun countText(count: Long): Text? =
    when {
        count >= 1_000_000 -> Text(Texts.count_millions, (count / 1_000_000).toInt())
        count >= 1_000 -> Text(Texts.count_thousands, (count / 1_000).toInt())
        else -> null
    }
