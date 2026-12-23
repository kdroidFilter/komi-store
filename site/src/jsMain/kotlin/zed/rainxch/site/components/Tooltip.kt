package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.Visibility
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.math.max
import kotlinx.browser.document
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.HTMLElement
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic

val TooltipStyle = CssStyle.base { Modifier.position(Position.Relative) }

val TooltipTextStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Absolute)
                .bottom(100.percent + 4.px)
                .left(50.percent)
                .zIndex(30)
                .translateX((-50).percent)
                .minWidth(40.px)
                .minHeight(24.px)
                .padding(topBottom = 4.px, leftRight = 8.px)
                .backgroundColor(Palette.OnSurface.value())
                .color(Palette.Surface.value())
                .whiteSpace(WhiteSpace.NoWrap)
                .pointerEvents(PointerEvents.None)
                .visibility(Visibility.Hidden)
                .opacity(0)
                .scale(0.8)
                .transition(
                    Transition.of("opacity", 75.ms),
                    Transition.of("scale", 75.ms),
                    Transition.of("visibility", 0.ms, delay = 75.ms),
                )
        }
        cssRule(".below") { Modifier.bottom(autoLength).top(100.percent + 4.px) }
        classic { Modifier.borderRadius(4.px).backgroundColor(Material.InverseSurface.value()).color(Material.InverseOnSurface.value()) }
    }

@InitSilk
fun initTooltip(ctx: InitSilkContext) {
    ctx.stylesheet.registerStyle(".tooltip:hover:not(.pressed) > .tooltip-text, .tooltip:has(:focus-visible) > .tooltip-text") {
        // A tap leaves no hover behind
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), "") {
            Modifier.visibility(Visibility.Visible).opacity(1).scale(1).transition(
                Transition.of("opacity", 150.ms),
                Transition.of("scale", 150.ms),
            )
        }
    }
}

/** Names what it holds, above it, when the pointer or the keyboard is on it. */
@Composable
fun Tooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Div(
        TooltipStyle.toModifier().then(modifier).toAttrs {
            onMouseEnter { (it.currentTarget as HTMLElement).run { placeLabel(); classList.remove("pressed") } }
            // It leaves with the click, and comes back with the next visit of the pointer
            onMouseDown { (it.currentTarget as HTMLElement).classList.add("pressed") }
            onFocusIn { (it.currentTarget as HTMLElement).placeLabel() }
        },
    ) {
        content()
        // The label is already the accessible name of the content
        Div(TooltipTextStyle.toModifier().ariaHidden().toAttrs()) { KomiText(text, role = TextRole.Caption, maxLines = 1) }
    }
}

/** Puts the label under when there is no room above, and slides it back when a side of the window would cut it. */
private fun HTMLElement.placeLabel() {
    val label = lastElementChild as HTMLElement
    label.classList.toggle("below", getBoundingClientRect().top < label.offsetHeight + 4)
    label.style.marginLeft = "0"
    val center = getBoundingClientRect().let { it.left + it.width / 2 }
    val half = label.offsetWidth / 2.0
    val overRight = max(center + half - document.documentElement!!.clientWidth, 0.0)
    label.style.marginLeft = "${max(half - center, 0.0) - overRight}px"
}
