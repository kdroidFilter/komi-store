package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.manga

enum class SurfaceElevation(
    internal val shadow: Int,
) { Flat(0), Card(6), Raised(10), Modal(14) }

enum class SurfacePaper { Surface, Background, Tinted }

/** The width of the border around what [innerPadding] pads: Compose measures its padding from the outer edge. */
val BorderWidth by StyleVariable<CSSLengthNumericValue>(0.px)

fun Modifier.innerPadding(
    top: Number = 0,
    leftRight: Number = 0,
    bottom: Number = top,
) = styleModifier {
    property("padding", "calc(${top}px - ${BorderWidth.value()}) calc(${leftRight}px - ${BorderWidth.value()}) calc(${bottom}px - ${BorderWidth.value()})")
}

@CssLayer("component-styles")
val SurfaceStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).color(Palette.OnSurface.value()).backgroundColor(Palette.Surface.value()) }
        manga {
            Modifier
                .setVariable(BorderWidth, 3.px)
                .border(3.px, LineStyle.Solid, Palette.Outline.value())
                .hardShadow(InkShadow.value().toString())
        }
        manga(".modal") { Modifier.setVariable(BorderWidth, 4.px).border { width(4.px) } }
        cssRule(".background") { Modifier.backgroundColor(Palette.Background.value()).color(Palette.OnBackground.value()) }
        classic { Modifier.borderRadius(16.px) }
        classic(".card") { Modifier.backgroundColor(Palette.SurfaceContainer.value()) }
        classic(":is(.raised, .modal)") { Modifier.backgroundColor(Palette.SurfaceContainerHigh.value()) }
        classic(".raised") { Modifier.styleModifier { property("box-shadow", "0 1px 3px 1px #00000026, 0 1px 2px #0000004d") } }
        classic(".modal") { Modifier.styleModifier { property("box-shadow", "0 2px 6px 2px #00000026, 0 1px 2px #0000004d") } }
        classic(".background") {
            Modifier.setVariable(BorderWidth, 1.px).backgroundColor(Palette.Background.value()).border(1.px, LineStyle.Solid, Palette.OutlineVariant.value())
        }
        classic(".tinted") { Modifier.backgroundColor(Material.SecondaryContainer.value()).color(Material.OnSecondaryContainer.value()) }
    }

/** The look of the app's `KomiSurface`: a panel inked with its hard shadow, or a tonal one. */
@Composable
fun surface(
    elevation: SurfaceElevation = SurfaceElevation.Card,
    paper: SurfacePaper = SurfacePaper.Surface,
    screentone: Boolean = false,
): Modifier =
    SurfaceStyle
        .toModifier()
        .classNames(elevation.name.lowercase(), paper.name.lowercase())
        .setVariable(InkShadow, elevation.shadow.px)
        .thenIf(screentone) { ScreentoneCornerStyle.toModifier() }

/** What a pressable surface adds to [surface]. */
@Composable
fun pressable(elevation: SurfaceElevation = SurfaceElevation.Card): Modifier =
    InkPressStyle.toModifier().then(RippleStyle.toModifier()).ink(elevation.shadow.px, inset = 2.px, lift = 3.px)
