package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded

/** The small filters of the forms: tinted ones over a list, `solid` ones in a sheet. */
@CssLayer("component-styles")
val PillButtonStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(6.px)
                .flexShrink(0)
                .padding(top = 6.px, right = 8.px, bottom = 6.px, left = 12.px)
                .border(1.px, LineStyle.Solid, Palette.Primary.value().faded(40))
                .backgroundColor(Palette.Surface.value())
                .color(Palette.Primary.value())
        }
        // The border is drawn over the padding
        cssRule(":not(.solid)") { Modifier.padding(top = 5.px, right = 7.px, bottom = 5.px, left = 11.px) }
        cssRule(".selected") { Modifier.backgroundColor(Palette.PrimaryTint.value()) }
        cssRule(".solid") {
            Modifier
                .padding(topBottom = 8.px, leftRight = 13.px)
                .border(1.px, LineStyle.Solid, Palette.Divider.value())
                .backgroundColor(Palette.SurfaceContainerHigh.value())
                .color(Palette.OnSurface.value())
        }
        cssRule(".solid.selected") {
            Modifier.border { color(Palette.Primary.value()) }.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value())
        }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
fun PillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    solid: Boolean = false,
    icon: IconData? = null,
    trailingIcon: IconData? = null,
) {
    PlainButton(
        onClick,
        PillButtonStyle
            .toModifier()
            .thenIf(selected) { Modifier.classNames("selected") }
            .thenIf(solid) { Modifier.classNames("solid") }
            .then(RippleStyle.toModifier())
            .then(modifier),
    ) {
        icon?.let { KomiIcon(it, size = 14.px) }
        KomiText(label, role = TextRole.LabelSmall, maxLines = 1, tag = "span")
        trailingIcon?.let { KomiIcon(it, size = 14.px) }
    }
}
