package zed.rainxch.starred.presentation.model

import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

enum class StarredSortRule(
    val label: TextKey,
) {
    RecentlyStarred(Texts.starred_picker_sort_recent),
    NameAsc(Texts.starred_picker_sort_alphabetical),
    StarsDesc(Texts.starred_picker_sort_stars),
    ;

    companion object {
        fun fromName(name: String?): StarredSortRule = entries.find { it.name == name } ?: RecentlyStarred
    }
}
