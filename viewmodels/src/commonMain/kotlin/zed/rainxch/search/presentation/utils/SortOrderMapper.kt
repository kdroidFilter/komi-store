package zed.rainxch.search.presentation.utils
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.search.presentation.model.SortOrderUi
import zed.rainxch.search.presentation.model.SortOrderUi.*

fun SortOrderUi.label(): TextKey =
    when (this) {
        Descending -> Texts.sort_order_descending
        Ascending -> Texts.sort_order_ascending
    }
