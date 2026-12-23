package zed.rainxch.site.theme

import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.ColorInterpolationMethod
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.css.functions.colorMix
import com.varabyte.kobweb.compose.ui.graphics.Colors
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.css.CSSColorValue
import org.jetbrains.compose.web.css.percent
import zed.rainxch.site.components.Divider

/** The colors of the look on screen (`PersonalityColors`): `themes.css`, written from the app's themes, gives them. */
object Palette {
    val Primary by StyleVariable<CSSColorValue>()
    val OnPrimary by StyleVariable<CSSColorValue>()
    val PrimaryContainer by StyleVariable<CSSColorValue>()
    val OnPrimaryContainer by StyleVariable<CSSColorValue>()
    val PrimaryTint by StyleVariable<CSSColorValue>()
    val OnPrimaryTint by StyleVariable<CSSColorValue>()
    val Background by StyleVariable<CSSColorValue>()
    val OnBackground by StyleVariable<CSSColorValue>()
    val Surface by StyleVariable<CSSColorValue>()
    val OnSurface by StyleVariable<CSSColorValue>()
    val SurfaceVariant by StyleVariable<CSSColorValue>()
    val OnSurfaceVariant by StyleVariable<CSSColorValue>()
    val SurfaceContainer by StyleVariable<CSSColorValue>()
    val SurfaceContainerHigh by StyleVariable<CSSColorValue>()
    val Outline by StyleVariable<CSSColorValue>()
    val OutlineVariant by StyleVariable<CSSColorValue>()
    val Divider by StyleVariable<CSSColorValue>()
    val Error by StyleVariable<CSSColorValue>()
    val OnError by StyleVariable<CSSColorValue>()
    val ErrorTint by StyleVariable<CSSColorValue>()
    val Shadow by StyleVariable<CSSColorValue>()
    val ScrimOverlay by StyleVariable<CSSColorValue>()
    val DisabledContent by StyleVariable<CSSColorValue>()
    val DisabledContainer by StyleVariable<CSSColorValue>()
    val ScreentoneOpacity by StyleVariable<Number>()
    val GridOpacity by StyleVariable<Number>()
}

/** The colors only Material's components of the Classic look use. */
object Material {
    val Primary by StyleVariable<CSSColorValue>(prefix = "m3")
    val Secondary by StyleVariable<CSSColorValue>(prefix = "m3")
    val Tertiary by StyleVariable<CSSColorValue>(prefix = "m3")
    val Error by StyleVariable<CSSColorValue>(prefix = "m3")
    val PrimaryContainer by StyleVariable<CSSColorValue>(prefix = "m3")
    val OnPrimaryContainer by StyleVariable<CSSColorValue>(prefix = "m3")
    val SurfaceContainerHigh by StyleVariable<CSSColorValue>(prefix = "m3")
    val SecondaryContainer by StyleVariable<CSSColorValue>(prefix = "m3")
    val OnSecondaryContainer by StyleVariable<CSSColorValue>(prefix = "m3")
    val Surface by StyleVariable<CSSColorValue>(prefix = "m3")
    val SurfaceContainerHighest by StyleVariable<CSSColorValue>(prefix = "m3")
    val InverseSurface by StyleVariable<CSSColorValue>(prefix = "m3")
    val InverseOnSurface by StyleVariable<CSSColorValue>(prefix = "m3")
    val InversePrimary by StyleVariable<CSSColorValue>(prefix = "m3")
    val ErrorContainer by StyleVariable<CSSColorValue>(prefix = "m3")
    val OnErrorContainer by StyleVariable<CSSColorValue>(prefix = "m3")
    val TertiaryContainer by StyleVariable<CSSColorValue>(prefix = "m3")
    val OnTertiaryContainer by StyleVariable<CSSColorValue>(prefix = "m3")
}

/** `StatusColors`: the states of issues, pull requests, advisories. */
object Status {
    val IssueOpen by StyleVariable<CSSColorValue>()
    val IssueClosed by StyleVariable<CSSColorValue>()
    val PullOpen by StyleVariable<CSSColorValue>()
    val PullMerged by StyleVariable<CSSColorValue>()
    val PullClosed by StyleVariable<CSSColorValue>()
    val SeverityCritical by StyleVariable<CSSColorValue>()
    val SeverityHigh by StyleVariable<CSSColorValue>()
    val SeverityMedium by StyleVariable<CSSColorValue>()
    val SeverityLow by StyleVariable<CSSColorValue>()
    val SeverityUnknown by StyleVariable<CSSColorValue>()
    val StatusReady by StyleVariable<CSSColorValue>()
    val StatusWarning by StyleVariable<CSSColorValue>()
    val StatusError by StyleVariable<CSSColorValue>()
}

/** `color.copy(alpha = percent / 100f)` */
fun CSSColorValue.faded(percent: Number): CSSColorValue =
    colorMix(ColorInterpolationMethod.Srgb, this to percent.toDouble().percent, Colors.Transparent)
