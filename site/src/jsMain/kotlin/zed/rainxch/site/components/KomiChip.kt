package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

enum class ChipKind { Info, Filter, Input, Tonal }

/** What the skew of a stamp takes on each side: the app draws the slant inside the width. */
private const val StampSlant = 2.39

@CssLayer("component-styles")
val ChipStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .justifyContent(JustifyContent.Center)
                .flexShrink(0)
                .gap(6.px)
                .height(28.px)
        }
        manga {
            Modifier
                .setVariable(BorderWidth, 2.px)
                .innerPadding(leftRight = 10)
                .border(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Background.value())
                .color(Palette.OnSurface.value())
        }
        manga(".small") { Modifier.height(24.px).innerPadding(leftRight = 9) }
        manga(":is(.filter, .input)") {
            Modifier
                .setVariable(BorderWidth, stroke(2.5))
                .height(34.px)
                .innerPadding(leftRight = 14)
                .backgroundColor(Palette.Surface.value())
                .transition(*Motion.Default.on("translate"))
        }
        manga(":is(.filter, .input).small") { Modifier.height(26.px).innerPadding(leftRight = 11) }
        manga(".selected") { Modifier.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
        manga(":is(.filter, .input).selected") { Modifier.hardShadow("2.5px") }
        manga(":is(button, a):active") { Modifier.styleModifier { property("translate", "0 1px") } }
        // The stamp: a parallelogram, a little turned. The skew is undone on the content
        manga(".stamp") {
            Modifier
                .rotate((-0.4).deg)
                .margin(leftRight = StampSlant.px)
                .innerPadding(leftRight = 14 - StampSlant)
                .styleModifier { property("transform", "skewX(-8deg)") }
        }
        manga(".stamp.odd") { Modifier.rotate(0.4.deg) }
        manga(".stamp > *") { Modifier.styleModifier { property("transform", "skewX(8deg)") } }

        classic {
            Modifier
                .height(32.px)
                .padding(leftRight = 15.px)
                .borderRadius(8.px)
                .gap(8.px)
                .justifyContent(JustifyContent.FlexStart)
                // Material keeps 48 px around a chip for the finger
                .margin(topBottom = 8.px)
                .border(1.px, LineStyle.Solid, Palette.OutlineVariant.value())
                .color(Palette.OnSurface.value())
        }
        // Material pads less on the side of an icon
        classic(".leading") { Modifier.padding { left(7.px) } }
        classic(":is(.filter, .input)") { Modifier.color(Palette.OnSurfaceVariant.value()) }
        classic(".selected") {
            Modifier
                .backgroundColor(Material.SecondaryContainer.value())
                .color(Material.OnSecondaryContainer.value())
                .border { color(Colors.Transparent) }
        }
        classic(".tonal") { Modifier.border { color(Colors.Transparent) }.backgroundColor(Palette.Surface.value()).color(Palette.OnSurfaceVariant.value()) }
        classic(".tonal.selected") { Modifier.backgroundColor(Palette.PrimaryContainer.value()).color(Palette.OnPrimaryContainer.value()) }
    }

/** A label, or a filter when it has an [onClick]. [index] varies the tilt of the stamps of a row. */
@Composable
fun KomiChip(
    label: String,
    modifier: Modifier = Modifier,
    kind: ChipKind = ChipKind.Info,
    small: Boolean = false,
    selected: Boolean = false,
    index: Int = 0,
    tilt: Boolean = true,
    icon: IconData? = null,
    iconSize: Int? = null,
    iconColor: CSSColorValue? = null,
    count: Int? = null,
    onRemove: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val filter = kind == ChipKind.Filter || kind == ChipKind.Input
    val defaultSize = if (!isManga()) 18 else if (small) 13 + (if (filter) 1 else 0) else 14 + (if (filter) 2 else 0)
    val look =
        ChipStyle
            .toModifier()
            .classNames(kind.name.lowercase())
            .thenIf(small) { Modifier.classNames("small") }
            .thenIf(selected) { Modifier.classNames("selected") }
            .thenIf(kind == ChipKind.Filter && tilt && count == null) { Modifier.classNames("stamp") }
            .thenIf(index % 2 != 0) { Modifier.classNames("odd") }
            .thenIf(icon != null) { Modifier.classNames("leading") }
            .then(modifier)
    val content: @Composable () -> Unit = {
        icon?.let { KomiIcon(it, iconColor?.let { color -> Modifier.color(color) } ?: Modifier, (iconSize ?: defaultSize).px) }
        KomiText(label, role = if (!isManga()) TextRole.Label else if (filter) TextRole.Stamp else TextRole.LabelSmall, maxLines = 1, tag = "span")
        count?.let {
            KomiText(
                it.toString(),
                Modifier
                    .padding(leftRight = 4.px)
                    .backgroundColor(if (selected) Palette.OnPrimaryTint.value() else Palette.SurfaceVariant.value()),
                TextRole.Mono,
                tag = "span",
            )
        }
        if (kind == ChipKind.Input) {
            PlainButton({ onRemove?.invoke() }, IconButtonStyle.toModifier().size(20.px).ariaLabel("Remove")) {
                KomiIcon(Icons.Filled.Close, size = defaultSize.px)
            }
        }
    }
    if (onClick == null) {
        Div(look.toAttrs()) { content() }
    } else {
        PlainButton(onClick, look.then(RippleStyle.toModifier()).thenIf(filter) { Modifier.attrsModifier { attr("aria-pressed", selected.toString()) } }) { content() }
    }
}
