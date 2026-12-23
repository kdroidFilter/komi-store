package zed.rainxch.site.components

import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import kotlin.js.json
import kotlin.math.hypot
import kotlin.math.max
import kotlinx.browser.document
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.css.*
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.pointerevents.PointerEvent
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.manga

/** Material's ripple, in the Classic look only: a veil when hovered or focused, a wave from where it is pressed. */
@CssLayer("component-styles")
val RippleStyle =
    CssStyle {
        classic { Modifier.position(Position.Relative).overflow(Overflow.Clip) }
        classic("::after") {
            Modifier
                .content("")
                .position(Position.Absolute)
                .top(0.px)
                .left(0.px)
                .size(100.percent)
                .pointerEvents(PointerEvents.None)
                .backgroundColor(Color.currentColor)
                .opacity(0)
                .transition(Transition.of("opacity", 15.ms))
        }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":is([data-personality=classic] *):not(:disabled):not(:has(button:hover)):hover::after") { Modifier.opacity(0.08) }
        classic(":focus-visible::after") { Modifier.opacity(0.1) }
    }

/** The same veil in the Manga look, for the few of its elements that keep Material's. With [RippleStyle]. */
@CssLayer("component-styles")
val HoverVeilStyle =
    CssStyle {
        manga { Modifier.position(Position.Relative) }
        manga("::after") {
            Modifier.content("").cover().pointerEvents(PointerEvents.None).backgroundColor(Color.currentColor).opacity(0)
        }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":is([data-personality=manga] *):not(:disabled):hover::after") { Modifier.opacity(0.08) }
    }

private const val WAVE_ALPHA = 0.1
private const val WAVE_MS = 225.0

/** Draws the waves of the [RippleStyle] elements, all from one listener. */
fun installRipples() {
    document.addEventListener("pointerdown", { event ->
        event as PointerEvent
        val host = (event.target as? Element)?.closest("[data-personality=classic] .ripple:not(:disabled)") as? HTMLElement
        if (event.button.toInt() == 0 && host != null) startWave(host, event)
    })
}

private fun startWave(
    host: HTMLElement,
    event: PointerEvent,
) {
    val bounds = host.getBoundingClientRect()
    val endRadius = hypot(bounds.width, bounds.height) / 2 + 10
    val startRadius = max(bounds.width, bounds.height) * 0.3
    val wave = document.createElement("span") as HTMLElement
    wave.style.cssText = "position:absolute;pointer-events:none;border-radius:50%;background:currentColor;" +
        "width:${endRadius * 2}px;height:${endRadius * 2}px;left:${-endRadius}px;top:${-endRadius}px;opacity:$WAVE_ALPHA"
    host.appendChild(wave)

    val scale = startRadius / endRadius
    wave.asDynamic().animate(
        arrayOf(
            json("transform" to "translate(${event.clientX - bounds.left}px, ${event.clientY - bounds.top}px) scale($scale)"),
            json("transform" to "translate(${bounds.width / 2}px, ${bounds.height / 2}px) scale(1)"),
        ),
        json("duration" to WAVE_MS, "fill" to "forwards"),
    )
    wave.asDynamic().animate(arrayOf(json("opacity" to 0), json("opacity" to WAVE_ALPHA)), json("duration" to 75))

    val ends = listOf("pointerup", "pointercancel", "dragstart")
    lateinit var release: (Event) -> Unit
    release = {
        ends.forEach { document.removeEventListener(it, release) }
        // The wave reaches its end before it fades
        val left = max(0.0, WAVE_MS - (it.timeStamp.toDouble() - event.timeStamp.toDouble()))
        val fade =
            wave.asDynamic().animate(
                arrayOf(json("opacity" to WAVE_ALPHA), json("opacity" to 0)),
                json("duration" to 150, "delay" to left, "fill" to "forwards"),
            )
        fade.onfinish = { wave.remove() }
    }
    ends.forEach { document.addEventListener(it, release) }
}
