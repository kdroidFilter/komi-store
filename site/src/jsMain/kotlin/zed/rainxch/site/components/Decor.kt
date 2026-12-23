package zed.rainxch.site.components

import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.modifiers.outline
import com.varabyte.kobweb.compose.ui.modifiers.outlineOffset
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.right
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.layer
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.layer.SilkLayer
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.css.CSSColorValue
import org.jetbrains.compose.web.css.CSSMediaQuery
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.px
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

/** One pixel of the screen: the app measures its dots in them, whatever the density. */
val ScreenPixel by StyleVariable<CSSLengthNumericValue>(1.px)

@InitSilk
fun initDecor(ctx: InitSilkContext) {
    ctx.stylesheet.layer(SilkLayer.BASE) {
        registerStyle(":root") {
            base { Modifier.setVariable(ScreenPixel, 1.px) }
            cssRule(CSSMediaQuery.Raw("(min-resolution: 1.5dppx)")) { Modifier.setVariable(ScreenPixel, 0.5.px) }
            cssRule(CSSMediaQuery.Raw("(min-resolution: 2.5dppx)")) { Modifier.setVariable(ScreenPixel, 0.33.px) }
        }
        registerStyleBase("[dir=rtl] .mirrored") { Modifier.styleModifier { property("scale", "-1 1") } }
        // The focus ring of the Manga look: 3 px at 3 px
        registerStyleBase(":focus-visible") {
            Modifier.outline(3.px, LineStyle.Solid, Palette.Primary.value()).outlineOffset(3.px)
        }
    }
}

/** The width of a line: as Compose, never less than what is asked, in whole pixels of the screen. */
fun stroke(width: Double): CSSLengthNumericValue =
    "round(up, ${width}px, ${ScreenPixel.value()})".unsafeCast<CSSLengthNumericValue>() // no type for `round`

/** A lattice of dots: `dotTileBrush`. The edge of each fades over a pixel, as an antialiased circle. */
fun Modifier.dots(
    color: CSSColorValue,
    radius: Double,
    spacing: Double,
    unit: String = ScreenPixel.value().toString(),
    offset: String = "0px",
): Modifier =
    styleModifier {
        property(
            "background-image",
            "radial-gradient(circle, $color calc($radius * $unit - 0.5 * ${ScreenPixel.value()}), " +
                "transparent calc($radius * $unit + 0.5 * ${ScreenPixel.value()}))",
        )
        property("background-size", "calc($spacing * $unit) calc($spacing * $unit)")
        property("background-position", offset)
    }

/** `screentoneCorner`: the dots that fade from the top corner of a panel, under its content. */
@CssLayer("component-styles")
val ScreentoneCornerStyle =
    CssStyle {
        manga("::before") {
            Modifier
                .content("")
                .position(Position.Absolute)
                .top((-3).px)
                .right((-3).px)
                .size(120.px, 90.px)
                .pointerEvents(PointerEvents.None)
                .opacity(Palette.ScreentoneOpacity.value())
                .dots(Palette.OnSurface.value(), 1.1, 5.0, offset = "calc(-2.5 * ${ScreenPixel.value()}) calc(-2.5 * ${ScreenPixel.value()})")
                .styleModifier {
                    // The mask ends at 70 % of the diagonal
                    property("mask-image", "radial-gradient(circle at top right, #000, transparent 105px)")
                }
        }
    }

/** The depth of what is pressed, set by each component: its hard shadow, and how far it stays from it when pressed. */
val InkShadow by StyleVariable<CSSLengthNumericValue>()
val InkInset by StyleVariable<CSSLengthNumericValue>(1.px)
val InkLift by StyleVariable<CSSLengthNumericValue>(2.px)

/** `inkPress`: lifts under the pointer, and lands on its shadow when pressed. */
@CssLayer("component-styles")
val InkPressStyle =
    CssStyle {
        manga {
            Modifier
                .hardShadow(InkShadow.value().toString())
                .transition(*Motion.Default.on("translate", "box-shadow"))
        }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":where([data-personality=manga] *):not(:disabled):hover") {
            Modifier.styleModifier { property("translate", "calc(-1 * ${InkLift.value()}) calc(-1 * ${InkLift.value()})") }
                .hardShadow("calc(${InkShadow.value()} + 3px)")
        }
        // A button of the card is pressed alone
        cssRule(":is([data-personality=manga] *):not(:disabled):active:not(:has(button:active))") {
            val pressed = "calc(${InkShadow.value()} - ${InkInset.value()})"
            Modifier.styleModifier { property("translate", "$pressed $pressed") }.hardShadow("0px")
        }
    }

fun Modifier.hardShadow(size: String): Modifier = styleModifier { property("box-shadow", "$size $size 0 ${Palette.Shadow.value()}") }

fun Modifier.ink(
    shadow: CSSLengthNumericValue,
    inset: CSSLengthNumericValue = 1.px,
    lift: CSSLengthNumericValue = 2.px,
): Modifier = setVariable(InkShadow, shadow).setVariable(InkInset, inset).setVariable(InkLift, lift)

/** `gridPaper`: the squared paper of the Manga look, which stays in place under what scrolls. */
val GridPaperStyle =
    CssStyle {
        manga {
            val line = "color-mix(in srgb, ${Palette.OnSurface.value()} calc(${Palette.GridOpacity.value()} * 50%), transparent)"
            Modifier.styleModifier {
                // Drawn across the edge of two pixels, half in each
                property("background-image", "linear-gradient($line 2px, transparent 2px), linear-gradient(90deg, $line 2px, transparent 2px)")
                property("background-size", "26px 26px")
                property("background-position", "-1px -1px")
            }
        }
    }

/** `speedLineWash`: 56 rays from the top corner of a bar. */
val SpeedLinesStyle =
    CssStyle {
        // Behind the content, over the background
        base { Modifier.styleModifier { property("isolation", "isolate") } }
        manga("::before") {
            Modifier
                .content("")
                .position(Position.Absolute)
                .zIndex(-1)
                .top((-126).px)
                .right((-84).px)
                .size(260.px)
                .pointerEvents(PointerEvents.None)
                .styleModifier {
                    property("background-color", Palette.OnSurface.value())
                    property("mask", "url(${BasePath.prependTo("/speed-lines.svg")}) center / 100% 100%")
                }
        }
    }

/** `screentoneFill`: an even field of dots over a whole surface. */
val ScreentoneFillStyle =
    CssStyle {
        manga { Modifier.cover().opacity(Palette.ScreentoneOpacity.value()).dots(Palette.OnSurface.value(), 1.0, 6.0) }
    }
