package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Width
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Nav
import org.koin.mp.KoinPlatform
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.domain.model.repository.FeedCategory
import zed.rainxch.core.domain.repository.BrowseFilterStore
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.navigation.Destination
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.desktop
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.wide

val SidebarStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.None) }
        desktop {
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(6.px)
                .position(Position.Sticky)
                .top(0.px)
                .height(100.vh)
                .flexShrink(0)
                .width(62.px)
                .padding(top = 12.px, left = 8.px, right = 5.px, bottom = 16.px)
                .overflow { x(Overflow.Clip); y(Overflow.Auto) }
                .backgroundColor(Palette.Surface.value())
                .borderRight(3.px, LineStyle.Solid, Palette.Outline.value())
        }
        wide {
            Modifier.width(216.px).gap(4.px).padding(top = 16.px, left = 12.px, right = 9.px, bottom = 16.px)
        }
        classic { Modifier.borderRight(1.px, LineStyle.Solid, Palette.OutlineVariant.value()) }
        cssRule(WindowSize.Desktop, ":where([data-personality=classic] *)") { Modifier.width(96.px).padding { right(7.px) } }
        cssRule(WindowSize.Wide, ":where([data-personality=classic] *)") { Modifier.width(216.px).padding { right(11.px) } }
    }

/** What only the wide sidebar shows, and what only the rail does. */
val WideOnlyStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.None) }
        wide { Modifier.display(DisplayStyle.Block) }
    }
val RailOnlyStyle = CssStyle { wide { Modifier.display(DisplayStyle.None) } }

val SidebarRowStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .justifyContent(JustifyContent.Center)
                .flexShrink(0)
                .width(100.percent)
                .minHeight(34.px)
        }
        cssRule(".nav") { Modifier.minHeight(40.px) }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":not(.selected):hover") { Modifier.backgroundColor(Palette.OnSurface.value().faded(8)) }
        manga(".selected") { Modifier.border(2.px, LineStyle.Solid, Palette.Outline.value()) }
        manga(".nav.selected") {
            Modifier
                .border(stroke(2.5), LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Primary.value())
                .color(Palette.OnPrimary.value())
                .hardShadow("3px")
        }
        classic { Modifier.borderRadius(12.px) }
        classic(".selected") { Modifier.backgroundColor(Palette.PrimaryContainer.value()) }
        classic(".nav") { Modifier.flexDirection(FlexDirection.Column).gap(4.px).minHeight(60.px).borderRadius(0.px).backgroundColor(Colors.Transparent) }
        wide { Modifier.justifyContent(JustifyContent.FlexStart).gap(9.px).minHeight(32.px).padding(leftRight = 6.px) }
        cssRule(WindowSize.Wide, ".category") { Modifier.minHeight(30.px) }
        cssRule(WindowSize.Wide, ".nav") { Modifier.minHeight(38.px).gap(10.px).padding(leftRight = 10.px) }
        cssRule(WindowSize.Wide, ":is([data-personality=manga] *).nav.selected") { Modifier.padding(leftRight = 7.5.px) }
        cssRule(WindowSize.Wide, ":is([data-personality=manga] *).selected:not(.nav)") { Modifier.border(0.px) }
        cssRule(WindowSize.Wide, ":is([data-personality=classic] *).selected:not(.nav)") { Modifier.backgroundColor(Colors.Transparent) }
        cssRule(WindowSize.Wide, ":is([data-personality=classic] *).nav") {
            // Material centers the item, a little to the side, and lets it take its own width
            Modifier
                .flexDirection(FlexDirection.Row)
                .minHeight(51.px)
                .width(Width.FitContent)
                .margin(leftRight = autoLength)
                .translateX(9.5.px)
                .gap(8.px)
                .padding(leftRight = 16.px)
                .borderRadius(28.px)
                .color(Palette.OnSurfaceVariant.value())
        }
        cssRule(WindowSize.Wide, ":is([data-personality=classic] *).nav.selected") {
            Modifier.backgroundColor(Material.SecondaryContainer.value()).color(Material.OnSecondaryContainer.value())
        }
    }

private val Platforms =
    listOf(DiscoveryPlatform.All, DiscoveryPlatform.Android, DiscoveryPlatform.Windows, DiscoveryPlatform.Macos, DiscoveryPlatform.Linux)

@Composable
fun Sidebar(
    path: String,
    unread: Int,
) {
    val section = Destination.of(path)
    val filters = remember { KoinPlatform.getKoin().get<BrowseFilterStore>() }
    val platform by filters.platform.collectAsState()
    val category by filters.category.collectAsState()
    Nav(SidebarStyle.toModifier().toAttrs()) {
        SidebarHeading(Texts.sidebar_browse, Texts.sidebar_browse_jp)
        Destination.entries.forEach { NavRow(it, selected = it == section, badge = it == Destination.Profile && unread > 0) }
        if (section != null && section != Destination.Profile) {
            Gap()
            SidebarHeading(Texts.sidebar_platform, Texts.sidebar_platform_jp)
            Platforms.forEach { PlatformRow(it, it == platform) { filters.setPlatform(it) } }
        }
        if (section == Destination.Explore) {
            Gap()
            SidebarHeading(Texts.sidebar_categories, Texts.sidebar_categories_jp)
            FeedCategory.entries.forEach { CategoryRow(it, it == category) { filters.setCategory(it) } }
        }
    }
}

val SidebarGapStyle =
    CssStyle {
        base { Modifier.height(2.px).flexShrink(0) }
        wide { Modifier.height(6.px) }
    }

@Composable
private fun Gap() = Div(SidebarGapStyle.toModifier().toAttrs())

@Composable
private fun SidebarHeading(
    title: TextKey,
    jp: TextKey,
) {
    Div(RailOnlyStyle.toModifier().padding(topBottom = 6.px).toAttrs()) {
        Div(Modifier.size(30.px, 2.5.px).margin(leftRight = autoLength).backgroundColor(Palette.Outline.value()).toAttrs())
    }
    Div(WideOnlyStyle.toModifier().toAttrs()) {
        Div(
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(6.px)
                .padding(top = 4.px, left = 4.px, bottom = 2.px)
                // Compose makes a line of Japanese 17 high, whatever its line height
                .thenIf(isManga()) { Modifier.minHeight(23.px) }
                .toAttrs(),
        ) {
            KomiText(stringResource(title), role = TextRole.Overline, color = Palette.OnSurfaceVariant.value(), maxLines = 1, tag = "h2")
            if (isManga()) KomiText(stringResource(jp), role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1)
        }
    }
}

/** The pill behind the icon of a selected destination, in the Classic rail. */
val RailIconStyle =
    CssStyle {
        base { Modifier.position(Position.Relative) }
        classic {
            Modifier.display(DisplayStyle.Grid).placeItems(AlignItems.Center, JustifyItems.Center).size(56.px, 32.px).borderRadius(16.px)
        }
        classic(".selected") {
            Modifier.backgroundColor(Material.SecondaryContainer.value()).color(Material.OnSecondaryContainer.value())
        }
        cssRule(WindowSize.Wide, ":is([data-personality=classic] *)") { Modifier.size(17.px).backgroundColor(Colors.Transparent) }
    }

@Composable
private fun NavRow(
    section: Destination,
    selected: Boolean,
    badge: Boolean,
) {
    val label = stringResource(section.title)
    val manga = isManga()
    SiteLink(
        section.route,
        SidebarRowStyle
            .toModifier()
            .classNames("nav")
            .thenIf(selected) { Modifier.classNames("selected").attrsModifier { attr("aria-current", "page") } }
            .ariaLabel(label),
    ) {
        Div(RailIconStyle.toModifier().thenIf(selected) { Modifier.classNames("selected") }.toAttrs()) {
            KomiIcon(if (selected) section.iconSelected else section.icon, size = 17.px)
            if (badge) KomiBadge(dot = true, corner = true)
        }
        if (!manga) Div(RailOnlyStyle.toModifier().toAttrs()) { KomiText(label, role = TextRole.LabelSmall, maxLines = 1) }
        Div(WideOnlyStyle.toModifier().flex(1, 1, 0.px).toAttrs()) { KomiText(label, role = TextRole.Label, maxLines = 1) }
        if (manga) Div(WideOnlyStyle.toModifier().opacity(0.8).toAttrs()) { KomiText(stringResource(section.kicker), role = TextRole.Caption, maxLines = 1) }
    }
}

/** A row of the filters: a button, pressed when it is the one chosen. */
@Composable
private fun FilterRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    category: Boolean = false,
    content: @Composable () -> Unit,
) {
    PlainButton(
        onClick,
        SidebarRowStyle
            .toModifier()
            .thenIf(selected) { Modifier.classNames("selected") }
            .thenIf(category) { Modifier.classNames("category") }
            .ariaLabel(label)
            .ariaPressed(selected),
    ) { content() }
}

val InkCheckboxStyle =
    CssStyle {
        base { Modifier.size(14.px).flexShrink(0).border(2.px, LineStyle.Solid, Palette.Outline.value()).color(Palette.OnPrimary.value()) }
        cssRule(".checked") { Modifier.backgroundColor(Palette.Primary.value()) }
        classic { Modifier.border(stroke(1.5), LineStyle.Solid, Palette.OutlineVariant.value()).borderRadius(4.px) }
        classic(".checked") { Modifier.border { color(Palette.Primary.value()) } }
    }

@Composable
private fun PlatformRow(
    platform: DiscoveryPlatform,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val label = if (platform == DiscoveryPlatform.All) stringResource(Texts.category_all) else platform.label
    FilterRow(label, selected, onClick) {
        Div(WideOnlyStyle.toModifier().toAttrs()) {
            Div(InkCheckboxStyle.toModifier().thenIf(selected) { Modifier.classNames("checked") }.toAttrs()) {
                if (selected) KomiIcon(Icons.Rounded.Check, size = 10.px)
            }
        }
        val icon = platform.icon
        if (icon != null) KomiIcon(icon, PlatformIconStyle.toModifier(), size = null) else Div(RailOnlyStyle.toModifier().toAttrs()) { KomiText(label, role = TextRole.Overline) }
        Div(WideOnlyStyle.toModifier().toAttrs()) { KomiText(label, role = TextRole.Label, maxLines = 1) }
    }
}

val PlatformIconStyle =
    CssStyle {
        base { Modifier.size(16.px) }
        wide { Modifier.size(14.px) }
    }

val InkDiamondStyle =
    CssStyle {
        base { Modifier.size(8.px).flexShrink(0).rotate(45.deg).border(stroke(1.5), LineStyle.Solid, Palette.OnSurfaceVariant.value()) }
        cssRule(".filled") { Modifier.border(0.px).backgroundColor(Palette.Primary.value()) }
        classic { Modifier.size(7.px).borderRadius(50.percent).border { color(Palette.OutlineVariant.value()) } }
    }

@Composable
private fun CategoryRow(
    category: FeedCategory,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val label = stringResource(category.label)
    FilterRow(label, selected, onClick, category = true) {
        Div(InkDiamondStyle.toModifier().thenIf(selected) { Modifier.classNames("filled") }.toAttrs())
        Div(WideOnlyStyle.toModifier().toAttrs()) {
            KomiText(label, role = TextRole.Label, color = (if (selected) Palette.OnSurface else Palette.OnSurfaceVariant).value(), maxLines = 1)
        }
    }
}

val BottomBarStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Fixed)
                .left(0.px)
                .right(0.px)
                .bottom(0.px)
                .zIndex(20)
                .display(DisplayStyle.Flex)
                .backgroundColor(Palette.Surface.value())
                .styleModifier { property("padding-bottom", "env(safe-area-inset-bottom)") } // no type for `env`
        }
        desktop { Modifier.display(DisplayStyle.None) }
        // In the tab card
        classic { Modifier.position(Position.Static).backgroundColor(Colors.Transparent).styleModifier { property("padding-bottom", "0") } }
    }

val BottomItemStyle =
    CssStyle {
        base {
        Modifier
            .flex(1, 1, 0.px)
            .height(66.px)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .justifyContent(JustifyContent.Center)
            .gap(4.px)
        }
        classic { Modifier.height(64.px) }
    }

val BottomPillStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).display(DisplayStyle.Grid).placeItems(AlignItems.Center, JustifyItems.Center).size(48.px, 30.px) }
        manga(".selected") {
            Modifier
                .border(stroke(2.5), LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Primary.value())
                .color(Palette.OnPrimary.value())
        }
        classic { Modifier.size(56.px, 32.px).borderRadius(16.px).color(Palette.OnSurfaceVariant.value()) }
        classic(".selected") { Modifier.backgroundColor(Material.SecondaryContainer.value()).color(Material.OnSecondaryContainer.value()) }
    }

/** The navigation of a phone. */
@Composable
fun BottomBar(
    section: Destination,
    unread: Int,
) {
    val manga = isManga()
    Nav(BottomBarStyle.toModifier().toAttrs()) {
        // Explore and the charts have a button for Search
        Destination.entries.filter { it != Destination.Search }.forEach { item ->
            val selected = item == section
            val look = Modifier.thenIf(selected) { Modifier.classNames("selected") }
            SiteLink(item.route, BottomItemStyle.toModifier().thenIf(selected) { Modifier.attrsModifier { attr("aria-current", "page") } }) {
                Div(BottomPillStyle.toModifier().then(look).toAttrs()) {
                    KomiIcon(if (selected) item.iconSelected else item.icon, size = (if (manga) 20 else 24).px)
                    if (item == Destination.Profile) KomiBadge(unread.coerceAtMost(1), corner = true)
                }
                KomiText(
                    stringResource(item.title),
                    role = TextRole.LabelSmall,
                    color = (if (selected) Palette.OnSurface else Palette.OnSurfaceVariant).value(),
                    maxLines = 1,
                )
            }
        }
    }
}
