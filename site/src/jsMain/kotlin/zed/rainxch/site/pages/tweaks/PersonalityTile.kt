package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import zed.rainxch.core.domain.model.appearance.AppPersonality
import zed.rainxch.site.components.BorderWidth
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.ariaPressed
import zed.rainxch.site.components.cover
import zed.rainxch.site.components.hardShadow
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.stroke
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.manga

val PersonalityTileStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).flex(1, 1, 0.px).minWidth(0.px).backgroundColor(Palette.Surface.value()) }
        // The frame is drawn over the preview
        cssRule("::before") { Modifier.content("").cover().zIndex(1).pointerEvents(PointerEvents.None).border(3.px, LineStyle.Solid, Palette.Divider.value()) }
        cssRule(".selected::before") { Modifier.border { color(Palette.Primary.value()) } }
        manga(".selected") { Modifier.hardShadow("5px") }
        classic { Modifier.borderRadius(16.px).overflow(Overflow.Clip) }
        classic("::before") { Modifier.borderRadius(16.px).border { width(stroke(1.5)) } }
        classic(".selected") { Modifier.styleModifier { property("box-shadow", "0 2px 6px #0000003d") } }
    }

val PreviewCheckStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Absolute)
                .top(6.px)
                .left(8.px)
                .size(22.px)
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .backgroundColor(Palette.Primary.value())
                .color(Palette.OnPrimary.value())
        }
        manga { Modifier.border(2.px, LineStyle.Solid, Palette.Outline.value()) }
        classic { Modifier.borderRadius(50.percent) }
    }

/** A look to choose, with its picture in small. */
@Composable
fun PersonalityTile(
    kind: AppPersonality,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val manga = kind == AppPersonality.MANGA
    PlainButton(
        onClick,
        PersonalityTileStyle
            .toModifier()
            .then(RippleStyle.toModifier())
            .thenIf(selected) { Modifier.classNames("selected") }
            .ariaPressed(selected),
    ) {
        Div((if (manga) MangaPreview else ClassicPreview).position(Position.Relative).height(96.px).padding(top = 16.px, leftRight = 12.px).ariaHidden().toAttrs()) {
            PreviewCard(manga)
            if (manga) {
                KomiText("ドン", Modifier.position(Position.Absolute).top(6.px).right(8.px).rotate((-6).deg), TextRole.Label, Palette.Primary.value(), maxLines = 1)
            }
            if (selected) Div(PreviewCheckStyle.toModifier().toAttrs()) { KomiIcon(Icons.Filled.Check, size = 13.px) }
        }
        Div(Modifier.padding(topBottom = 9.px, leftRight = 11.px).toAttrs()) {
            KomiText(if (manga) "Manga" else "Classic", role = TextRole.Stamp, color = Palette.OnSurface.value())
            KomiText(
                if (manga) "Inked comic panels" else "Clean Material 3",
                Modifier.margin(top = 1.px),
                TextRole.LabelSmall,
                Palette.OnSurfaceVariant.value(),
            )
        }
    }
}

/** Its squares are closer than the page's, and darker. */
private val MangaPreview: Modifier
    get() {
        val line = "color-mix(in srgb, ${Palette.OnSurface.value()} calc((${Palette.GridOpacity.value()} + 0.02) * 50%), transparent)"
        return Modifier.backgroundColor(Palette.Background.value()).styleModifier {
            property("background-image", "linear-gradient($line 2px, transparent 2px), linear-gradient(90deg, $line 2px, transparent 2px)")
            property("background-size", "14px 14px")
            property("background-position", "-1px -1px")
        }
    }

private val ClassicPreview = Modifier.backgroundColor(Color("#eef1f6"))

/** A card of each look, whatever the one of the page: the colors of the Classic one are its own. */
@Composable
private fun PreviewCard(manga: Boolean) {
    val ink = Palette.OnSurface.value()
    val row = Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).height(44.px)
    val card =
        if (manga) {
            row
                .setVariable(BorderWidth, stroke(2.5))
                .innerPadding(9, 9)
                .backgroundColor(Palette.Surface.value())
                .border(BorderWidth.value(), LineStyle.Solid, ink)
                .styleModifier { property("box-shadow", "3px 3px 0 $ink") }
        } else {
            row
                .padding(8.px)
                .borderRadius(14.px)
                .backgroundColor(Colors.White)
                .border(1.px, LineStyle.Solid, Color("#d4dae6"))
                .styleModifier { property("box-shadow", "0 1px 4px #00000033") }
        }
    Div(card.toAttrs()) {
        val square = Modifier.size(26.px).flexShrink(0)
        Div(
            (if (manga) square.rotate((-3).deg).backgroundColor(Palette.Primary.value()).border(2.px, LineStyle.Solid, ink) else square.borderRadius(8.px).backgroundColor(Color("#5b76f7")))
                .toAttrs(),
        )
        Div(Modifier.flex(1, 1, 0.px).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(5.px).toAttrs()) {
            Div(Modifier.size(70.percent, 7.px).then(if (manga) Modifier.backgroundColor(ink) else Modifier.borderRadius(4.px).backgroundColor(Color("#33415c"))).toAttrs())
            Div(Modifier.size(90.percent, 5.px).then(if (manga) Modifier.backgroundColor(ink.faded(45)) else Modifier.borderRadius(3.px).backgroundColor(Color("#aab4c8"))).toAttrs())
        }
    }
}
