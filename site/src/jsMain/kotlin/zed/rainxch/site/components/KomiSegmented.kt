package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga

@CssLayer("component-styles")
val SegmentedStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).flexShrink(0) }
        manga {
            Modifier
                .border(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Surface.value())
                .hardShadow(InkShadow.value().toString())
        }
        classic { Modifier.gap(3.px) }
    }

@CssLayer("component-styles")
val SegmentStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .justifyContent(JustifyContent.Center)
                .gap(8.px)
                .padding(leftRight = 12.px)
        }
        manga { Modifier.color(Palette.OnSurface.value()) }
        // The frame is over the first and the last ones
        manga(":first-child") { Modifier.styleModifier { property("padding-left", "calc(12px - ${BorderWidth.value()})") } }
        manga(":last-child") { Modifier.styleModifier { property("padding-right", "calc(12px - ${BorderWidth.value()})") } }
        manga(":not(:first-child)") { Modifier.borderLeft(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value()) }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":is([data-personality=manga] *):hover") { Modifier.backgroundColor(Palette.SurfaceVariant.value()) }
        manga("[aria-pressed=true]") { Modifier.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
        classic { Modifier.borderRadius(8.px).backgroundColor(Palette.SurfaceVariant.value()).color(Palette.OnSurfaceVariant.value()) }
        classic(":first-child") { Modifier.borderRadius(999.px, 8.px, 8.px, 999.px) }
        classic(":last-child") { Modifier.borderRadius(8.px, 999.px, 999.px, 8.px) }
        classic("[aria-pressed=true]") { Modifier.borderRadius(999.px).backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
    }

/** `KomiSegmented`: one of a few [items], each with its label. [label] names the choice for the screen readers. */
@Composable
fun <T> KomiSegmented(
    selected: T,
    items: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    label: String,
    size: IconButtonSize = IconButtonSize.Sm,
) {
    val manga = isManga()
    Div(
        SegmentedStyle
            .toModifier()
            .role("group")
            .ariaLabel(label)
            .height(size.box.px)
            .setVariable(BorderWidth, stroke(size.border))
            .setVariable(InkShadow, size.shadow.px)
            .toAttrs(),
    ) {
        items.forEach { (value, title) ->
            PlainButton(
                { onSelect(value) },
                SegmentStyle.toModifier().then(RippleStyle.toModifier()).ariaPressed(value == selected).minWidth(size.box.px),
            ) { KomiText(title, role = if (manga) TextRole.Stamp else TextRole.Label, maxLines = 1, tag = "span") }
        }
    }
}
