package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

/** The switch of each look: a square knob in an ink frame, or Material's, whose knob grows when it is on. */
@CssLayer("component-styles")
val SwitchStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).flexShrink(0) }
        cssRule("::before") { Modifier.content("").position(Position.Absolute).pointerEvents(PointerEvents.None) }
        manga {
            Modifier
                .size(52.px, 30.px)
                .setVariable(BorderWidth, stroke(2.5))
                .border(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.SurfaceVariant.value())
                .transition(*Motion.Default.on("background-color"))
        }
        manga("::before") {
            Modifier
                .cover(4.px - BorderWidth.value())
                .size(22.px)
                .border(2.px, LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Surface.value())
                .transition(*Motion.Default.on("translate", "background-color"))
        }
        manga("[aria-checked=true]") { Modifier.backgroundColor(Palette.Primary.value()) }
        manga("[aria-checked=true]::before") {
            Modifier.backgroundColor(Palette.OnPrimary.value()).styleModifier { property("translate", "22px 0") }
        }
        manga(":disabled") { Modifier.opacity(0.45) }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":is([data-personality=manga] *):not(:disabled):hover") {
            Modifier.outline(3.px, LineStyle.Solid, Palette.Primary.value()).outlineOffset(3.px)
        }
        classic {
            Modifier
                .size(52.px, 32.px)
                // Material keeps 48 px for the finger
                .margin(topBottom = 8.px)
                .border(2.px, LineStyle.Solid, Palette.Outline.value())
                .borderRadius(16.px)
                .backgroundColor(Palette.SurfaceVariant.value())
                .transition(*Motion.FastEffects.on("background-color", "border-color"))
        }
        classic("::before") {
            Modifier
                .top(2.px)
                .left(2.px)
                .size(24.px)
                .scale(0.667)
                .borderRadius(50.percent)
                .backgroundColor(Palette.Outline.value())
                .transition(*Motion.Bouncy.on("translate", "scale"), *Motion.FastEffects.on("background-color"))
        }
        classic("[aria-checked=true]") { Modifier.border { color(Palette.Primary.value()) }.backgroundColor(Palette.Primary.value()) }
        classic("[aria-checked=true]::before") {
            Modifier.scale(1).backgroundColor(Palette.OnPrimary.value()).styleModifier { property("translate", "20px 0") }
        }
        classic(":not(:disabled):active::before") { Modifier.scale(1.167) }
        classic(":disabled") { Modifier.opacity(0.38) }
        classic("[aria-checked=true]:disabled") {
            Modifier.opacity(1).border { color(Colors.Transparent) }.backgroundColor(Palette.OnSurface.value().faded(12))
        }
        classic("[aria-checked=true]:disabled::before") { Modifier.backgroundColor(Palette.Surface.value()) }
    }

/** `KomiSwitch`. [label] is for the screen readers: the text is beside it. */
@Composable
fun KomiSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    PlainButton(
        { onCheckedChange(!checked) },
        SwitchStyle
            .toModifier()
            .role("switch")
            .ariaLabel(label)
            .attrsModifier { attr("aria-checked", checked.toString()) }
            .then(modifier),
        enabled,
    ) {}
}
