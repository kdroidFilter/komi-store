package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.selectors.focus
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Span
import org.w3c.dom.HTMLElement
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga

sealed interface MenuEntry

data class MenuItem(
    val label: String,
    val icon: IconData? = null,
    val subtitle: String? = null,
    val selected: Boolean = false,
    val danger: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
) : MenuEntry

data object MenuDivider : MenuEntry

@CssLayer("component-styles")
val MenuItemStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(11.px)
                .width(100.percent)
                .minHeight(40.px)
                .padding(leftRight = 14.px)
        }
        cssRule(".danger") { Modifier.color(Palette.Error.value()) }
        cssRule(":disabled") { Modifier.opacity(0.4) }
        manga(":not(:disabled):is(:hover, :active)") { Modifier.backgroundColor(Palette.OnSurface.value().faded(6)) }
        classic {
            Modifier
                .minHeight(48.px)
                .gap(12.px)
                .padding(topBottom = 8.px, leftRight = 12.px)
                .borderRadius(4.px)
        }
        classic(".selected") {
            Modifier.borderRadius(12.px).backgroundColor(Material.TertiaryContainer.value()).color(Material.OnTertiaryContainer.value())
        }
    }

/** `KomiMenuList`: the options of a menu, in a popup or a sheet. [close] comes before the action of the one picked. */
@Composable
fun MenuList(
    entries: List<MenuEntry>,
    close: () -> Unit,
) {
    val manga = isManga()
    // Without its check, an option to pick keeps the room of one
    val pickOne = !manga && entries.any { it is MenuItem && it.selected }
    Div(Modifier.role("menu").toAttrs()) {
        entries.forEach { entry ->
            when (entry) {
                MenuDivider -> Divider(margin = if (manga) 0 else 4)
                is MenuItem -> MenuRow(entry, manga, pickOne, close)
            }
        }
    }
}

@Composable
private fun MenuRow(
    item: MenuItem,
    manga: Boolean,
    pickOne: Boolean,
    close: () -> Unit,
) {
    val iconSize = (if (manga) 17 else 24).px
    PlainButton(
        onClick = {
            close()
            item.onClick()
        },
        MenuItemStyle
            .toModifier()
            .then(RippleStyle.toModifier())
            .role("menuitem")
            .thenIf(item.danger) { Modifier.classNames("danger") }
            .thenIf(item.selected) { Modifier.classNames("selected") },
        item.enabled,
    ) {
        when {
            item.selected && !manga -> KomiIcon(Icons.Rounded.Check, size = iconSize)
            item.icon != null -> KomiIcon(item.icon, size = iconSize)
            pickOne -> Span(Modifier.size(iconSize).toAttrs())
        }
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).display(DisplayStyle.Grid).toAttrs()) {
            KomiText(item.label, role = TextRole.Label, maxLines = 1, ellipsis = true)
            item.subtitle?.let { KomiText(it, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 2) }
        }
        if (item.selected && manga) KomiIcon(Icons.Filled.Check, Modifier.color(Palette.Primary.value()), 16.px)
    }
}

@CssLayer("component-styles")
val DropdownStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Fixed)
                .margin(0.px)
                .padding(topBottom = 8.px)
                .minWidth(112.px)
                .maxWidth(280.px)
                .border(0.px)
                .color(Palette.OnSurface.value())
                .backgroundColor(Palette.Surface.value())
                .overflow { y(Overflow.Auto) }
        }
        // The app draws the frame over the menu's own room
        manga { Modifier.padding(topBottom = 5.px).border(3.px, LineStyle.Solid, Palette.Outline.value()) }
        manga(" [role=menuitem]") { Modifier.padding(leftRight = 11.px) }
        classic {
            Modifier.padding(4.px).borderRadius(16.px).styleModifier { property("box-shadow", "0 2px 6px 2px #00000026, 0 1px 2px #0000004d") }
        }
    }

/** `KomiDropdown`: a menu under its [trigger], a sheet on a phone unless [inBar]. */
@Composable
fun Dropdown(
    entries: List<MenuEntry>,
    inBar: Boolean = false,
    trigger: @Composable (open: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val sheet = !WindowSize.isDesktop() && !inBar
    var anchor by remember { mutableStateOf<HTMLElement?>(null) }

    Div(
        Modifier.toAttrs {
            ref {
                anchor = it
                onDispose { }
            }
        },
    ) { trigger { expanded = true } }

    if (!expanded) return
    if (sheet) {
        KomiSheet({ expanded = false }, SheetPlacement.Bottom) { MenuList(entries) { expanded = false } }
        return
    }
    Div(
        DropdownStyle.toModifier().toAttrs {
            attr("popover", "auto")
            ref { menu ->
                menu.asDynamic().showPopover()
                anchor?.let { menu.placeUnder(it) }
                menu.querySelector("button")?.let { (it as HTMLElement).focus() }
                onDispose { }
            }
            addEventListener("toggle") { event -> if (event.nativeEvent.asDynamic().newState == "closed") expanded = false }
        },
    ) { MenuList(entries) { expanded = false } }
}

/** Under the start of [anchor], or its end, or above it, wherever the window has room. */
private fun HTMLElement.placeUnder(anchor: HTMLElement) {
    val from = anchor.getBoundingClientRect()
    val left = if (from.left + offsetWidth <= window.innerWidth) from.left else from.right - offsetWidth
    val top = if (from.bottom + offsetHeight <= window.innerHeight) from.bottom else (from.top - offsetHeight).coerceAtLeast(0.0)
    style.left = "${left.coerceAtLeast(0.0)}px"
    style.top = "${top}px"
}
