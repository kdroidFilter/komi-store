package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.map
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.isManga

/** The feed's sources know nothing of iOS: Search does. */
private val FeedPlatforms = DiscoveryPlatform.entries - DiscoveryPlatform.Ios

/** The actions of Explore and of the charts on a phone: Search, and the platform. The sidebar has them elsewhere. */
@Composable
fun FeedBarActions(
    platform: DiscoveryPlatform,
    onSelect: (DiscoveryPlatform) -> Unit,
) {
    // The tab card of the Classic look has them
    if (!isManga()) return
    KomiIconButton(Icons.Rounded.Search, stringResource(Texts.feed_cd_search), {}, size = IconButtonSize.Sm, href = SiteRoutes.SEARCH)
    PlatformButton(platform, onSelect)
}

@Composable
fun PlatformButton(
    platform: DiscoveryPlatform,
    onSelect: (DiscoveryPlatform) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val all = platform == DiscoveryPlatform.All
    KomiButton(
        { open = true },
        if (all) stringResource(Texts.feed_platform_all) else platform.label,
        size = ButtonSize.Sm,
        leadingIcon = platform.icon,
        trailingIcon = Icons.Rounded.KeyboardArrowDown,
    )
    if (!open) return
    KomiSheet({ open = false }, SheetPlacement.Bottom, stringResource(Texts.feed_platform_picker_title), stringResource(Texts.feed_platform_picker_title_jp)) { close ->
        val allLabel = stringResource(Texts.feed_platform_all)
        MenuList(
            FeedPlatforms.map { option ->
                MenuItem(
                    if (option == DiscoveryPlatform.All) allLabel else option.label,
                    option.icon ?: Icons.Rounded.Devices,
                    selected = option == platform,
                ) { onSelect(option) }
            },
            close,
        )
    }
}
