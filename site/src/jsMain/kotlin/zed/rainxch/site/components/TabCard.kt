package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Visibility
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.koin.mp.KoinPlatform
import org.w3c.dom.events.Event
import zed.rainxch.core.domain.repository.BrowseFilterStore
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.navigation.Destination
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.desktop
import zed.rainxch.site.theme.on

val TabCardStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Fixed)
                .left(12.px)
                .right(12.px)
                .maxWidth(560.px)
                .margin(leftRight = autoLength)
                .zIndex(20)
                .borderRadius(28.px)
                .backgroundColor(Palette.SurfaceContainerHigh.value())
                .styleModifier {
                    property("bottom", "calc(8px + env(safe-area-inset-bottom))") // no type for `env`
                    property("box-shadow", "0 1px 5px #0000001f, 0 6px 10px #0000003d")
                }
        }
        desktop { Modifier.display(DisplayStyle.None) }
    }

/** The row of the tabs, which folds while the page scrolls down. */
val TabCardTabsStyle =
    CssStyle {
        base {
            Modifier.display(DisplayStyle.Grid).gridTemplateRows { size(1.fr) }.transition(*Motion.Bouncy.on("grid-template-rows"), *Motion.FastEffects.on("opacity"))
        }
        cssRule(".folded") { Modifier.gridTemplateRows { size(0.fr) }.opacity(0) }
        cssRule(" > *") { Modifier.minHeight(0.px).overflow(Overflow.Hidden) }
        cssRule(".folded > *") { Modifier.visibility(Visibility.Hidden) }
    }

val TabToggleStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Relative)
                .size(40.px)
                .flexShrink(0)
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .borderRadius(20.px)
                .backgroundColor(Material.SecondaryContainer.value())
                .color(Material.OnSecondaryContainer.value())
                .transition(*Motion.Bouncy.on("scale", "margin-left"), *Motion.FastEffects.on("opacity"))
        }
        cssRule(".unfolded") { Modifier.scale(0).opacity(0).margin(left = (-44).px).visibility(Visibility.Hidden) }
    }

/** `KomiTabCard`: the Classic look's navigation on a phone, with the search and the platform over the tabs. */
@Composable
fun TabCard(
    section: Destination,
    unread: Int,
) {
    val filters = remember { KoinPlatform.getKoin().get<BrowseFilterStore>() }
    val platform by filters.platform.collectAsState()
    var folded by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        var last = window.scrollY
        val listener: (Event) -> Unit = {
            val now = window.scrollY.coerceAtLeast(0.0)
            if (now != last) folded = now > last
            last = now
        }
        window.addEventListener("scroll", listener)
        onDispose { window.removeEventListener("scroll", listener) }
    }

    Div(TabCardStyle.toModifier().toAttrs()) {
        Div(
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(4.px)
                .minHeight(64.px)
                .padding(leftRight = 8.px)
                .toAttrs(),
        ) {
            PlainButton(
                { folded = false },
                TabToggleStyle
                    .toModifier()
                    .ariaLabel(stringResource(Texts.show_tabs))
                    .thenUnless(folded) { Modifier.classNames("unfolded") },
            ) {
                KomiIcon(section.iconSelected)
                if (unread > 0) KomiBadge(dot = true, corner = true)
            }
            SearchPill()
            if (section != Destination.Profile) PlatformButton(platform, filters::setPlatform)
        }
        Div(TabCardTabsStyle.toModifier().thenIf(folded) { Modifier.classNames("folded") }.toAttrs()) {
            BottomBar(section, unread)
        }
    }
}

@Composable
private fun SearchPill() {
    SiteLink(
        SiteRoutes.SEARCH,
        RippleStyle
            .toModifier()
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(12.px)
            .flex(1, 1, 0.px)
            .minWidth(0.px)
            .height(48.px)
            .padding(leftRight = 16.px)
            .borderRadius(24.px)
            .backgroundColor(Material.SurfaceContainerHighest.value())
            .color(Palette.OnSurfaceVariant.value()),
    ) {
        KomiIcon(Icons.Rounded.Search)
        KomiText(stringResource(Texts.search_repositories_hint), role = TextRole.Reading, maxLines = 1, ellipsis = true)
    }
}
