package zed.rainxch.site.theme

import com.varabyte.kobweb.compose.css.CSSTimeNumericValue
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.TransitionTimingFunction
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.web.css.AnimationTimingFunction
import org.jetbrains.compose.web.css.ms

/** A Compose spring as a transition: `linear()` takes the points of its curve, until less than 1/1000 is left. */
class Spring(
    stiffness: Double,
    private val damping: Double = 1.0,
) {
    private val omega = sqrt(stiffness)
    private val end = (if (damping < 1) 6.9 / damping else 9.2) / omega

    val milliseconds = end * 1000
    val duration: CSSTimeNumericValue = milliseconds.ms
    val easing: TransitionTimingFunction =
        (0..STEPS)
            .joinToString(", ", "linear(", ")") { step -> (1 - left(end * step / STEPS)).asDynamic().toFixed(3) as String }
            .unsafeCast<TransitionTimingFunction>()
    val animationEasing = easing.unsafeCast<AnimationTimingFunction>()

    /** What is left of the way at [time]. */
    private fun left(time: Double): Double {
        val decay = exp(-damping * omega * time)
        if (damping >= 1) return (1 + omega * time) * decay
        val pulse = omega * sqrt(1 - damping * damping)
        return decay * (cos(pulse * time) + damping * omega / pulse * sin(pulse * time))
    }

    private companion object {
        const val STEPS = 32
    }
}

object Motion {
    /** The default of `animate*AsState`. */
    val Default = Spring(1500.0)

    /** The Classic look's `bouncySpatial` and `fastEffects`. */
    val Bouncy = Spring(380.0, damping = 0.8)
    val FastEffects = Spring(3800.0)

    /** `FastOutSlowInEasing`, the default of `tween`. */
    val Easing = AnimationTimingFunction.cubicBezier(0.4, 0.0, 0.2, 1.0)
    val TransitionEasing = TransitionTimingFunction.cubicBezier(0.4, 0.0, 0.2, 1.0)
}

fun Spring.on(vararg properties: String): Array<Transition.Listable> =
    properties.map { Transition.of(it, duration, easing) }.toTypedArray()
