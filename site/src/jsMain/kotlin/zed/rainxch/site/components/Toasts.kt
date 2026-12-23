package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.TransformOrigin
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.Spring
import zed.rainxch.site.theme.Status
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga

enum class ToastTone { Default, Success, Warning, Danger, Info }

data class Toast(
    val id: Int,
    val message: String,
    val tone: ToastTone,
    val action: Pair<String, () -> Unit>?,
)

/** `KomiToastState`: the messages at the bottom of the window, the three last ones. */
object Toasts {
    private var lastId = 0
    val shown = mutableStateListOf<Toast>()

    fun show(
        message: String,
        tone: ToastTone = ToastTone.Default,
        action: Pair<String, () -> Unit>? = null,
    ) {
        shown += Toast(++lastId, message, tone, action)
        if (shown.size > 3) shown.removeAt(0)
    }

    fun dismiss(toast: Toast) {
        shown.remove(toast)
    }
}

val ToastInKeyframes = Keyframes { from { Modifier.opacity(0).scale(0.96).translateY(100.percent) } }
val ToastOutKeyframes = Keyframes { to { Modifier.opacity(0).translateY(33.percent) } }
val ToastTimeKeyframes = Keyframes { to { Modifier.scaleX(0) } }

private val ToastSpring = Spring(stiffness = 700.0, damping = 0.9)
private const val LEAVE_MS = 200

val ToastStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Relative)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .width(100.percent)
                .maxWidth(440.px)
                .pointerEvents(PointerEvents.Auto)
                .animation(ToastInKeyframes.toAnimation(ToastSpring.duration, ToastSpring.animationEasing))
        }
        cssRule(".leaving") {
            Modifier.animation(ToastOutKeyframes.toAnimation(LEAVE_MS.ms, Motion.Easing, fillMode = AnimationFillMode.Forwards))
        }
        manga {
            Modifier
                .gap(11.px)
                .padding(top = 8.px, leftRight = 9.px, bottom = 13.px)
                .backgroundColor(Palette.Surface.value())
                .border(3.px, LineStyle.Solid, Palette.Outline.value())
                .hardShadow("5px")
        }
        classic {
            Modifier
                .gap(10.px)
                .minHeight(48.px)
                .padding(topBottom = 6.px, leftRight = 16.px)
                .borderRadius(4.px)
                .color(Material.InverseOnSurface.value())
                .backgroundColor(Material.InverseSurface.value())
        }
    }

/** How long the message stays: it waits under the pointer. */
val ToastTimeStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Absolute)
                .left(0.px)
                .bottom(0.px)
                .size(100.percent, 5.px)
                .transformOrigin(TransformOrigin.Left)
        }
        // No type for `animation-play-state` alone
        cssRule(":where(:hover > *)") { Modifier.styleModifier { property("animation-play-state", "paused") } }
        classic { Modifier.opacity(0) }
    }

val ToastHostStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Fixed)
                .left(0.px)
                .right(0.px)
                .bottom(0.px)
                .padding(16.px)
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .alignItems(AlignItems.Center)
                .gap(10.px)
                .zIndex(30)
                .pointerEvents(PointerEvents.None)
        }
        cssRule(CSSMediaQuery.Raw(WindowSize.PHONE), ".tab") { Modifier.bottom(BottomBarHeight) }
    }

@Composable
fun ToastHost(aboveBar: Boolean) {
    Div(ToastHostStyle.toModifier().thenIf(aboveBar) { Modifier.classNames("tab") }.role("status").toAttrs()) {
        Toasts.shown.forEach { toast -> key(toast.id) { ToastPanel(toast) } }
    }
}

@Composable
private fun ToastPanel(toast: Toast) {
    val manga = isManga()
    var leaving by remember { mutableStateOf(false) }
    if (leaving) {
        LaunchedEffect(Unit) {
            delay(LEAVE_MS.milliseconds)
            Toasts.dismiss(toast)
        }
    }
    val cue =
        when (toast.tone) {
            ToastTone.Default -> Palette.Primary.value()
            ToastTone.Success -> Status.StatusReady.value()
            ToastTone.Warning -> Status.StatusWarning.value()
            ToastTone.Danger -> Status.StatusError.value()
            ToastTone.Info -> Palette.OnSurface.value()
        }
    val icon =
        when (toast.tone) {
            ToastTone.Success -> Icons.Filled.Check
            ToastTone.Warning -> Icons.Filled.Warning
            ToastTone.Danger -> Icons.Filled.Close
            ToastTone.Info -> Icons.Filled.Info
            ToastTone.Default -> null
        }
    Div(ToastStyle.toModifier().thenIf(leaving) { Modifier.classNames("leaving") }.toAttrs()) {
        icon?.let {
            val stamp =
                if (manga) {
                    Modifier
                        .size(30.px)
                        .rotate((-4).deg)
                        .display(DisplayStyle.Grid)
                        .placeItems(AlignItems.Center, JustifyItems.Center)
                        .flexShrink(0)
                        .backgroundColor(cue)
                        .color(if (toast.tone == ToastTone.Info) Palette.Background.value() else Palette.OnError.value())
                        .border(stroke(2.5), LineStyle.Solid, Palette.Outline.value())
                } else {
                    Modifier.color(if (toast.tone == ToastTone.Info) Material.InverseOnSurface.value() else cue)
                }
            Div(stamp.toAttrs()) { KomiIcon(it, size = (if (manga) 18 else 20).px) }
        }
        KomiText(toast.message, Modifier.flex(1, 1, 0.px), maxLines = 2)
        toast.action?.let { (label, onClick) ->
            PlainButton({
                onClick()
                leaving = true
            }) { KomiText(label, role = TextRole.Label, color = if (manga) Palette.Primary.value() else Material.InversePrimary.value()) }
        }
        if (toast.action == null) {
            val box =
                if (manga) {
                    Modifier.size(26.px).backgroundColor(Palette.Background.value()).border(2.px, LineStyle.Solid, Palette.Outline.value())
                } else {
                    Modifier.size(40.px)
                }
            PlainButton({ leaving = true }, IconButtonStyle.toModifier().then(box).ariaLabel("Dismiss")) {
                KomiIcon(Icons.Filled.Close, size = (if (manga) 14 else 24).px)
            }
        }
        Div(
            ToastTimeStyle
                .toModifier()
                .backgroundColor(cue)
                .animation(ToastTimeKeyframes.toAnimation((if (toast.action != null) 6 else 4).s, AnimationTimingFunction.Linear, fillMode = AnimationFillMode.Forwards))
                .toAttrs { addEventListener("animationend") { leaving = true } },
        )
    }
}
