package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AnimationIterationCount
import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Span
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.classic

val ProgressTurnKeyframes = Keyframes { to { Modifier.rotate(360.deg) } }
val ProgressArcKeyframes =
    Keyframes {
        from { Modifier.styleModifier { property("stroke-dasharray", "10 100") } }
        50.percent { Modifier.styleModifier { property("stroke-dasharray", "87 100") } }
        to { Modifier.styleModifier { property("stroke-dasharray", "10 100"); property("stroke-dashoffset", "-100") } }
    }

val CircularProgressStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Block)
                .flexShrink(0)
                .animation(ProgressTurnKeyframes.toAnimation(4.s, AnimationTimingFunction.Linear, iterationCount = AnimationIterationCount.Infinite))
        }
        cssRule(" circle") {
            Modifier
                .styleModifier { property("fill", "none"); property("stroke", "currentColor"); property("transform", "rotate(-90deg)"); property("transform-origin", "center") }
                .animation(ProgressArcKeyframes.toAnimation(1.5.s, Motion.Easing, iterationCount = AnimationIterationCount.Infinite))
        }
        cssRule(".determinate, .determinate circle") { Modifier.styleModifier { property("animation", "none") } }
        classic(" circle") { Modifier.styleModifier { property("stroke-linecap", "round") } }
    }

/** A wait in a button or a row, or how far something is when [progress] is known. */
@Composable
fun CircularProgress(
    size: CSSLengthNumericValue = 48.px,
    modifier: Modifier = Modifier,
    strokeWidth: Double = 4.0,
    color: CSSColorValue = Palette.Primary.value(),
    progress: Float? = null,
) {
    val dash = progress?.let { """ stroke-dasharray="${it * 100} 100"""" }.orEmpty()
    Span(
        CircularProgressStyle
            .toModifier()
            .size(size)
            .color(color)
            .role("progressbar")
            .thenIf(progress != null) { Modifier.classNames("determinate") }
            .then(modifier)
            .toAttrs {
                ref { element ->
                    val width = strokeWidth * 48 / element.getBoundingClientRect().width.coerceAtLeast(1.0)
                    element.innerHTML = """<svg viewBox="0 0 48 48" width="100%" height="100%" style="display:block">""" +
                        """<circle cx="24" cy="24" r="${24 - width / 2}" pathLength="100" stroke-width="$width"$dash/></svg>"""
                    onDispose { }
                }
            },
    )
}

/** A screen that waits for its content. */
@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) = CircularProgress(modifier = modifier)
