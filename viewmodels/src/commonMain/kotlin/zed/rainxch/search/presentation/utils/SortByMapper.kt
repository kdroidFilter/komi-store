package zed.rainxch.search.presentation.utils
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.search.presentation.model.SortByUi
import zed.rainxch.search.presentation.model.SortByUi.*

fun SortByUi.label(): TextKey =
    when (this) {
        MostStars -> Texts.sort_most_stars
        MostForks -> Texts.sort_most_forks
        BestMatch -> Texts.sort_best_match
        RecentlyUpdated -> Texts.sort_recently_updated
        RecentlyReleased -> Texts.sort_recently_released
    }
