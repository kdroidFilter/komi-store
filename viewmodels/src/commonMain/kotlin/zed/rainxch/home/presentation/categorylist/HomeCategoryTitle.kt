package zed.rainxch.home.presentation.categorylist

import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.home.domain.model.HomeCategory

val HomeCategory.titleText: TextKey
    get() =
        when (this) {
            HomeCategory.HOT_RELEASE -> Texts.home_section_hot_releases
            HomeCategory.TRENDING -> Texts.home_section_trending_now
            HomeCategory.MOST_POPULAR -> Texts.home_section_most_popular
        }
