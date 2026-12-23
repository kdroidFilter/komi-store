package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ul
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

@CssLayer("component-styles")
val ListContainerStyle =
    CssStyle {
        base { Modifier.listStyle(ListStyleType.None).padding(0.px) }
        manga {
            Modifier
                .backgroundColor(Palette.Surface.value())
                .border(3.px, LineStyle.Solid, Palette.Outline.value())
                .hardShadow("4px")
        }
        classic { Modifier.padding(6.px).borderRadius(16.px).backgroundColor(Palette.SurfaceContainer.value()) }
        // Material's segmented list: a tile for each row
        classic(".tiles") {
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(2.px)
                .padding(0.px)
                .backgroundColor(Colors.Transparent)
        }
        classic(".tiles > li") { Modifier.borderRadius(4.px).overflow(Overflow.Clip).backgroundColor(Palette.SurfaceContainer.value()) }
        classic(".tiles > li:first-child") { Modifier.borderRadius(16.px, 16.px, 4.px, 4.px) }
        classic(".tiles > li:last-child") { Modifier.borderRadius(4.px, 4.px, 16.px, 16.px) }
    }

/** `KomiListContainer`: the frame of rows that go together. */
@Composable
fun KomiListContainer(content: @Composable () -> Unit) {
    Ul(ListContainerStyle.toModifier().toAttrs()) { content() }
}

/** `KomiList`: rows that lead somewhere, each on its own tile in the Classic look. */
@Composable
fun KomiList(content: @Composable () -> Unit) {
    Ul(ListContainerStyle.toModifier().classNames("tiles").toAttrs()) { content() }
}

/** The app draws the frame over its rows: the first and the last ones give it the room back. */
@CssLayer("component-styles")
val ListRowStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).width(100.percent) }
        manga { Modifier.gap(14.px).padding(topBottom = 12.px, leftRight = 11.px) }
        manga(":is(li:first-child > *)") { Modifier.padding { top(9.px) } }
        manga(":is(li:last-child > *)") { Modifier.padding { bottom(9.px) } }
        manga(":is(a, button)") { Modifier.transition(*Motion.Default.on("background-color")) }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":is([data-personality=manga] *):is(a, button):hover") {
            Modifier.backgroundColor(Palette.SurfaceVariant.value())
        }
        classic { Modifier.gap(16.px).padding(topBottom = 10.px, leftRight = 12.px).borderRadius(12.px) }
    }

val ListItemStyle =
    CssStyle {
        base { Modifier.position(Position.Relative) }
        cssRule(":not(:last-child)::after") {
            Modifier.content("").position(Position.Absolute).left(0.px).right(0.px).bottom(0.px).pointerEvents(PointerEvents.None)
        }
        manga(":not(:last-child)::after") { Modifier.height(2.px).backgroundColor(Palette.Outline.value()) }
        // The rounded corners of the row cut its line
        classic(":not(:last-child)::after") { Modifier.left(8.px).right(8.px).height(1.px).backgroundColor(Palette.OutlineVariant.value()) }
        classic(":is(.tiles > *)::after") { Modifier.display(DisplayStyle.None) }
    }

val RowIconStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Grid).placeItems(AlignItems.Center, JustifyItems.Center).flexShrink(0) }
        manga {
            Modifier
                .size(42.px)
                .border(2.px, LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Background.value())
                .color(Palette.OnSurface.value())
        }
        classic {
            Modifier
                .size(40.px)
                .borderRadius(50.percent)
                .backgroundColor(Palette.SurfaceContainerHigh.value())
                .color(Palette.OnSurfaceVariant.value())
        }
        cssRule(".destructive") { Modifier.color(Palette.Error.value()) }
    }

/** `KomiListRow`: a title, what explains it, and what can be done with it: a link, a button, or its [trailing]. */
@Composable
fun KomiListRow(
    title: String,
    subtitle: String? = null,
    icon: IconData? = null,
    href: String? = null,
    onClick: (() -> Unit)? = null,
    strong: Boolean = false,
    destructive: Boolean = false,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    val row = ListRowStyle.toModifier().thenIf(href != null || onClick != null) { RippleStyle.toModifier() }.then(modifier)
    val content: @Composable () -> Unit = {
        icon?.let {
            Div(RowIconStyle.toModifier().thenIf(destructive) { Modifier.classNames("destructive") }.toAttrs()) { KomiIcon(it, size = 22.px) }
        }
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            KomiText(
                title,
                role = if (strong) TextRole.CardTitle else TextRole.ItemTitle,
                color = if (destructive) Palette.Error.value() else null,
                maxLines = 1,
                ellipsis = true,
            )
            subtitle?.let { KomiText(it, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true) }
        }
        trailing()
    }
    Li(ListItemStyle.toModifier().toAttrs()) {
        when {
            href != null -> SiteLink(href, row) { content() }
            onClick != null -> PlainButton(onClick, row) { content() }
            else -> Div(row.toAttrs()) { content() }
        }
    }
}

/** A row that leads to another page, or opens something. */
@Composable
fun KomiDrillRow(
    title: String,
    subtitle: String? = null,
    icon: IconData? = null,
    href: String? = null,
    unread: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    KomiListRow(title, subtitle, icon, href, onClick) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
            if (unread) {
                val dot = Modifier.size(8.px).backgroundColor(Palette.Error.value())
                Div(dot.thenUnless(isManga()) { Modifier.borderRadius(50.percent) }.toAttrs())
            }
            RowChevron()
        }
    }
}

@Composable
fun RowChevron(modifier: Modifier = Modifier) {
    KomiIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, Modifier.color(Palette.OnSurfaceVariant.value()).then(modifier), 20.px)
}
