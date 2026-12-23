package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.manga

@CssLayer("component-styles")
val BadgeStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .justifyContent(JustifyContent.Center)
                .minWidth(16.px)
                .height(16.px)
                .backgroundColor(Palette.Error.value())
                .color(Palette.OnError.value())
        }
        manga {
            Modifier
                .setVariable(BorderWidth, 2.px)
                .innerPadding(leftRight = 4)
                .border(2.px, LineStyle.Solid, Palette.Outline.value())
                .hardShadow("1.5px")
        }
        manga(".medium") { Modifier.minWidth(20.px).height(20.px).innerPadding(leftRight = 5).hardShadow("2px") }
        manga(".dot") { Modifier.minWidth(0.px).padding(0.px).size(9.px) }
        cssRule(".neutral") { Modifier.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
        classic { Modifier.borderRadius(8.px).padding(leftRight = 4.px) }
        classic(".dot") { Modifier.minWidth(0.px).padding(0.px).size(6.px) }
        cssRule(".corner") { Modifier.position(Position.Absolute).top((-5).px).right((-5).px) }
        manga(".dot.corner") { Modifier.top(0.px).right(0.px) }
        classic(".corner") { Modifier.top(2.px).right(13.px) }
        classic(".dot.corner") { Modifier.top((-2).px).right((-6).px) }
    }

/** A count, or a [dot]; [corner] puts it on the top corner of its parent. */
@Composable
fun KomiBadge(
    count: Int = 0,
    modifier: Modifier = Modifier,
    dot: Boolean = false,
    neutral: Boolean = false,
    medium: Boolean = false,
    corner: Boolean = false,
) {
    if (!dot && count <= 0) return
    val classes = listOfNotNull("dot".takeIf { dot }, "neutral".takeIf { neutral }, "medium".takeIf { medium }, "corner".takeIf { corner })
    Div(BadgeStyle.toModifier().classNames(*classes.toTypedArray()).then(modifier).toAttrs()) {
        if (!dot) KomiText(if (count > 99) "99+" else count.toString(), role = TextRole.LabelSmall, tag = "span")
    }
}
