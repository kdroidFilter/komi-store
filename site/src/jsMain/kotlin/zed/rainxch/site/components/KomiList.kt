package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ul
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.manga

@CssLayer("component-styles")
val ListContainerStyle =
    CssStyle {
        base { Modifier.listStyle(ListStyleType.None).margin(0.px).padding(0.px) }
        manga {
            Modifier
                .backgroundColor(Palette.Surface.value())
                .border(3.px, LineStyle.Solid, Palette.Outline.value())
                .hardShadow("4px")
        }
        classic { Modifier.padding(6.px).borderRadius(16.px).backgroundColor(Palette.SurfaceContainer.value()) }
    }

/** `KomiListContainer`: the frame of rows that go together. */
@Composable
fun KomiListContainer(content: @Composable () -> Unit) {
    Ul(ListContainerStyle.toModifier().toAttrs()) { content() }
}

/** The app draws the frame over its rows: the first and the last ones give it the room back. */
@CssLayer("component-styles")
val ListRowStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).position(Position.Relative) }
        manga { Modifier.gap(14.px).padding(topBottom = 12.px, leftRight = 11.px) }
        manga(":first-child") { Modifier.padding { top(9.px) } }
        manga(":last-child") { Modifier.padding { bottom(9.px) } }
        manga(":not(:last-child)::after") {
            Modifier.content("").position(Position.Absolute).left(0.px).right(0.px).bottom(0.px).height(2.px).backgroundColor(Palette.Outline.value())
        }
        classic { Modifier.gap(16.px).padding(topBottom = 10.px, leftRight = 12.px).borderRadius(12.px) }
        classic(":not(:last-child)::after") {
            Modifier.content("").position(Position.Absolute).left(0.px).right(0.px).bottom(0.px).height(1.px).backgroundColor(Palette.OutlineVariant.value())
        }
    }

/** `KomiListRow`: a title, what explains it, and what can be done with it. */
@Composable
fun KomiListRow(
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
) {
    Li(ListRowStyle.toModifier().toAttrs()) {
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            KomiText(title, role = TextRole.ItemTitle, maxLines = 1, ellipsis = true)
            subtitle?.let { KomiText(it, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true) }
        }
        trailing()
    }
}
