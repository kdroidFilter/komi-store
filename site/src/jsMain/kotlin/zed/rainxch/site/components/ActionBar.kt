package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.EventTarget
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.Shapes
import zed.rainxch.site.theme.on

/** True inside the floating bar of the Classic look, where the buttons have no face of their own. */
val LocalInBar = compositionLocalOf { false }

/** `shadowElevation` of 6 dp, under a cut shape. */
private const val FLOATING_SHADOW = "drop-shadow(0 4px 4px #00000026) drop-shadow(0 1px 1.5px #0000004d)"

/** The height of what a screen keeps under the floating bar. */
val ActionBarLift by StyleVariable<CSSLengthNumericValue>(0.px)

val ActionBarStyle =
    CssStyle.base {
        // Takes no room: it hangs from the bottom of what scrolls
        Modifier.position(Position.Sticky).height(0.px).zIndex(12).pointerEvents(PointerEvents.None).styleModifier { property("top", "100%") }
    }

val ActionBarRowStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Absolute)
                .bottom(ActionBarLift.value())
                .left(0.px)
                .right(0.px)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(12.px)
                .padding(top = 8.px, leftRight = 16.px, bottom = 12.px)
        }
        cssRule(" > *") { Modifier.pointerEvents(PointerEvents.Auto) }
        cssRule(".settling") { Modifier.transition(*Motion.Default.on("translate")) }
    }

val ActionPillStyle =
    CssStyle.base {
        Modifier
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .height(64.px)
            .gap(8.px)
            .padding(leftRight = 8.px)
            .borderRadius(32.px)
            .backgroundColor(Palette.SurfaceContainerHigh.value())
            .color(Palette.OnSurface.value())
            .styleModifier { property("filter", FLOATING_SHADOW) }
    }

/**
 * `KomiActionBar` of the Classic look: back, the screen's [actions] and its floating button, within the reach of the
 * thumb. It leaves with a scroll down and comes back with a scroll up.
 */
@Composable
fun ActionBar(
    back: (@Composable () -> Unit)?,
    actions: (@Composable () -> Unit)?,
    fab: (@Composable () -> Unit)? = null,
) {
    Div(
        ActionBarStyle.toModifier().toAttrs {
            ref { bar ->
                val stop = bar.followScroll()
                onDispose { stop() }
            }
        },
    ) {
        Div(ActionBarRowStyle.toModifier().toAttrs()) {
            back?.invoke()
            Div(Modifier.flex(1, 1, 0.px).styleModifier { property("pointer-events", "none") }.toAttrs())
            CompositionLocalProvider(LocalInBar provides true) {
                actions?.let { Div(ActionPillStyle.toModifier().toAttrs()) { it() } }
                fab?.invoke()
            }
        }
    }
}

/** Puts the bar at the bottom of the window, or of the pane that holds it, and moves it with its scroll. */
private fun HTMLElement.followScroll(): () -> Unit {
    val pane = generateSequence(parentElement) { it.parentElement }.find { window.getComputedStyle(it).overflowY == "auto" }
    style.top = if (pane == null) "100dvh" else "100%"
    val source: EventTarget = pane ?: window
    val row = firstElementChild as HTMLElement

    fun position() = pane?.scrollTop ?: window.scrollY
    var last = position()
    var hidden = 0.0
    val scrolled: (Event) -> Unit = {
        val now = position()
        hidden = (hidden + now - last).coerceIn(0.0, row.offsetHeight.toDouble())
        last = now
        row.classList.remove("settling")
        row.style.setProperty("translate", "0 ${hidden}px")
    }
    // Never stays halfway
    val settled: (Event) -> Unit = {
        hidden = if (hidden > row.offsetHeight / 2.0) row.offsetHeight.toDouble() else 0.0
        row.classList.add("settling")
        row.style.setProperty("translate", "0 ${hidden}px")
    }
    source.addEventListener("scroll", scrolled)
    source.addEventListener("scrollend", settled)
    return {
        source.removeEventListener("scroll", scrolled)
        source.removeEventListener("scrollend", settled)
    }
}

private val CookieContainer by StyleVariable<CSSColorValue>()
private val CookieContent by StyleVariable<CSSColorValue>()

/** `KomiCookieButton`: it dips under the finger, rounds into a circle and turns its icon. */
val CookieStyle =
    CssStyle {
        base { Modifier.size(56.px).styleModifier { property("filter", FLOATING_SHADOW) }.transition(*Motion.Bouncy.on("scale")) }
        cssRule(":active") { Modifier.scale(0.8) }
        cssRule(" > *") {
            Modifier
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .size(56.px)
                .outline(0.px)
                .backgroundColor(CookieContainer.value())
                .color(CookieContent.value())
                .styleModifier { property("clip-path", Shapes.COOKIE_9) }
                .transition(*Motion.Bouncy.on("clip-path"))
        }
        cssRule(":active > *") { Modifier.styleModifier { property("clip-path", Shapes.COOKIE_9_PRESSED) } }
        cssRule(" > * > span") { Modifier.transition(*Motion.Bouncy.on("rotate")) }
        cssRule(":active > * > span") { Modifier.rotate(180.deg) }
        cssRule(" > :focus-visible") { Modifier.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
    }

@Composable
fun CookieButton(
    icon: IconData,
    label: String,
    onClick: () -> Unit,
    container: CSSColorValue = Palette.SurfaceContainerHigh.value(),
    content: CSSColorValue = Palette.OnSurface.value(),
) {
    Tooltip(label) {
        Div(CookieStyle.toModifier().setVariable(CookieContainer, container).setVariable(CookieContent, content).toAttrs()) {
            PlainButton(onClick, Modifier.ariaLabel(label)) { KomiIcon(icon) }
        }
    }
}
