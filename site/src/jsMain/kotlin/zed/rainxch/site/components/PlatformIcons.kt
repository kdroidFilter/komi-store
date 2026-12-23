package zed.rainxch.site.components

import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.site.resources.AppIcons
import zed.rainxch.site.resources.IconData

/** `DiscoveryPlatform.toIcon` */
val DiscoveryPlatform.icon: IconData?
    get() =
        when (this) {
            DiscoveryPlatform.All -> null
            DiscoveryPlatform.Android -> AppIcons.Android
            DiscoveryPlatform.Macos -> AppIcons.Macos
            DiscoveryPlatform.Windows -> AppIcons.Windows
            DiscoveryPlatform.Linux -> AppIcons.Linux
            DiscoveryPlatform.Ios -> AppIcons.Ios
        }
