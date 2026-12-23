package zed.rainxch.core.presentation.utils

import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.domain.model.repository.FeedCategory
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

val FeedCategory.label: TextKey
    get() =
        when (this) {
            FeedCategory.All -> Texts.category_all
            FeedCategory.Ai -> Texts.feed_category_ai
            FeedCategory.Privacy -> Texts.feed_category_privacy
            FeedCategory.Networking -> Texts.feed_category_networking
            FeedCategory.Media -> Texts.feed_category_media
            FeedCategory.Social -> Texts.feed_category_social
            FeedCategory.Reading -> Texts.feed_category_reading
            FeedCategory.Tools -> Texts.feed_category_tools
        }

/** The platform's own name, the same in every language; [DiscoveryPlatform.All] has a text of its own in each place. */
val DiscoveryPlatform.label: String
    get() =
        when (this) {
            DiscoveryPlatform.All -> "All"
            DiscoveryPlatform.Android -> "Android"
            DiscoveryPlatform.Macos -> "macOS"
            DiscoveryPlatform.Windows -> "Windows"
            DiscoveryPlatform.Linux -> "Linux"
            DiscoveryPlatform.Ios -> "iOS"
        }
