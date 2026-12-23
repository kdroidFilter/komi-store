package zed.rainxch.favourites.presentation.model

import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

enum class FavouritesSortRule(
    val label: TextKey,
) {
    RecentlyAdded(Texts.sort_recently_added),
    NameAsc(Texts.sort_name),
    ;

    companion object {
        fun fromName(name: String?): FavouritesSortRule = entries.find { it.name == name } ?: RecentlyAdded
    }
}
