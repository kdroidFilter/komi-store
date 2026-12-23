package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.functions.min
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.selectors.focus
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.js.json
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.browser.document
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.TagElement
import org.w3c.dom.HTMLDialogElement
import org.w3c.dom.HTMLElement
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.Spring
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga

/** `defaultSpatial` of each look. */
private val MangaSpatial = Spring(stiffness = 700.0, damping = 0.9)
private val ClassicSpatial = Spring(stiffness = 380.0, damping = 0.8)

val SheetInKeyframes = Keyframes { from { Modifier.translateY(100.percent) } }
val SheetOutKeyframes = Keyframes { to { Modifier.translateY(100.percent) } }
val DialogInKeyframes = Keyframes { from { Modifier.opacity(0).scale(0.92).rotate((-0.5).deg) } }
val ScrimInKeyframes = Keyframes { from { Modifier.opacity(0) } }
val ScrimOutKeyframes = Keyframes { to { Modifier.opacity(0) } }

private const val LEAVE_MS = 200

@InitSilk
fun initModal(ctx: InitSilkContext) {
    // The page under an open dialog doesn't scroll
    ctx.stylesheet.registerStyleBase(":root:has(dialog:modal)") { Modifier.overflow(Overflow.Hidden) }
}

@CssLayer("component-styles")
val ModalStyle =
    CssStyle {
        base {
            Modifier
                .maxWidth(100.vw)
                .maxHeight(100.vh)
                .padding(0.px)
                .border(0.px)
                .color(Palette.OnSurface.value())
                .backgroundColor(Colors.Transparent)
                .overflow(Overflow.Visible)
                .outline(0.px)
        }
        cssRule("::backdrop") {
            Modifier.backgroundColor(Palette.ScrimOverlay.value()).animation(ScrimInKeyframes.toAnimation(200.ms))
        }
        // Compose's own scrims: the one of its desktop dialogs, and Material's under a sheet
        cssRule(".center::backdrop") { Modifier.backgroundColor(Colors.Black.faded(60)) }
        classic(".bottom::backdrop") { Modifier.backgroundColor(Colors.Black.faded(32)) }
        cssRule(".leaving::backdrop") {
            Modifier.animation(ScrimOutKeyframes.toAnimation(LEAVE_MS.ms, fillMode = AnimationFillMode.Forwards))
        }
        cssRule(".bottom") {
            Modifier
                .width(100.percent)
                .maxWidth(640.px)
                .margin(top = autoLength, leftRight = autoLength, bottom = 0.px)
                .animation(SheetInKeyframes.toAnimation(MangaSpatial.duration, MangaSpatial.animationEasing))
        }
        cssRule(".bottom.leaving") {
            Modifier.animation(SheetOutKeyframes.toAnimation(LEAVE_MS.ms, Motion.Easing, fillMode = AnimationFillMode.Forwards))
        }
        cssRule(".center") {
            Modifier
                .margin(autoLength)
                .animation(DialogInKeyframes.toAnimation(MangaSpatial.duration, MangaSpatial.animationEasing))
        }
        cssRule(".center.leaving") { Modifier.animation(ScrimOutKeyframes.toAnimation(LEAVE_MS.ms, fillMode = AnimationFillMode.Forwards)) }
        classic(".bottom") { Modifier.animation(SheetInKeyframes.toAnimation(ClassicSpatial.duration, ClassicSpatial.animationEasing)) }
    }

/** A `<dialog>` over the page: Escape, the backdrop and the focus are the browser's. [onDismiss] comes after its exit. */
@Composable
fun Modal(
    onDismiss: () -> Unit,
    bottom: Boolean,
    modifier: Modifier = Modifier,
    dismissible: Boolean = true,
    content: @Composable (close: () -> Unit) -> Unit,
) {
    var leaving by remember { mutableStateOf(false) }
    val close = { leaving = true }
    val phone = !WindowSize.isDesktop()
    if (leaving) {
        LaunchedEffect(Unit) {
            delay(LEAVE_MS.milliseconds)
            onDismiss()
        }
    }
    TagElement<HTMLDialogElement>(
        "dialog",
        ModalStyle
            .toModifier()
            .classNames(if (bottom) "bottom" else "center")
            .thenIf(leaving) { Modifier.classNames("leaving") }
            .then(modifier)
            .toAttrs {
                attr("tabindex", "-1")
                ref { dialog ->
                    val opener = document.activeElement as? HTMLElement
                    dialog.showModal()
                    // The browser gives the focus to the first field, which opens the keyboard of a phone
                    if (phone) dialog.focus()
                    onDispose {
                        dialog.close()
                        // The dialog has left the page by now: the browser no longer gives the focus back
                        opener?.asDynamic()?.focus(json("preventScroll" to true))
                    }
                }
                addEventListener("cancel") { event ->
                    event.preventDefault()
                    if (dismissible) close()
                }
                // The dialog itself is hit only outside its content: on the backdrop
                onClick { event -> if (dismissible && event.target == event.currentTarget) close() }
            },
    ) { content(close) }
}

val DialogPanelStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(14.px)
                .width(min(100.vw - 70.px, 580.px))
                .innerPadding(20, 20)
        }
        classic {
            Modifier
                .width(min(100.vw - 70.px, 560.px))
                .minWidth(280.px)
                .gap(16.px)
                .padding(24.px)
                .borderRadius(28.px)
        }
    }

val DialogActionsStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).justifyContent(JustifyContent.FlexEnd).gap(8.px) }
        classic { Modifier.margin(top = 8.px) }
    }

/** `KomiDialog`: an icon, a title, a text, and its [buttons], the main one last. */
@Composable
fun KomiDialog(
    onDismiss: () -> Unit,
    title: String,
    icon: IconData? = null,
    iconColor: CSSColorValue = Palette.Primary.value(),
    buttons: @Composable (close: () -> Unit) -> Unit,
    text: @Composable () -> Unit,
) {
    Modal(onDismiss, bottom = false) { close ->
        Div(surface(SurfaceElevation.Modal).then(DialogPanelStyle.toModifier()).toAttrs()) {
            icon?.let { KomiIcon(it, Modifier.color(iconColor)) }
            KomiText(title, role = TextRole.CardTitle, tag = "h2")
            text()
            Div(DialogActionsStyle.toModifier().toAttrs()) { buttons(close) }
        }
    }
}

enum class SheetPlacement { Auto, Bottom, Center }

val SheetPanelStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Relative)
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .maxHeight(85.vh)
                .backgroundColor(Palette.Background.value())
                .padding(top = 14.px, leftRight = 16.px, bottom = 22.px)
        }
        cssRule(".center") {
            Modifier.maxHeight(90.vh).width(min(100.vw - 48.px, 520.px)).padding(top = 16.px, leftRight = 12.px, bottom = 20.px)
        }
        // The app counts neither the line of its top edge nor, in Classic, the handle
        manga { Modifier.maxHeight(85.vh + 4.px).borderTop(4.px, LineStyle.Solid, Palette.Outline.value()) }
        manga(".center") { Modifier.maxHeight(90.vh).border(4.px, LineStyle.Solid, Palette.Outline.value()).hardShadow("14px") }
        classic {
            Modifier
                .backgroundColor(Palette.Surface.value())
                .maxHeight(85.vh + 48.px)
                .borderRadius(28.px, 28.px, 0.px, 0.px)
                .padding(top = 0.px, leftRight = 24.px, bottom = 24.px)
        }
        classic(".center") {
            Modifier.maxHeight(90.vh).width(min(100.vw - 70.px, 520.px)).backgroundColor(Palette.SurfaceContainerHigh.value()).borderRadius(16.px).padding(24.px).hardShadow("0px")
        }
    }

val SheetHandleStyle =
    CssStyle {
        base { Modifier.flexShrink(0).alignSelf(AlignSelf.Center) }
        manga { Modifier.size(46.px, 5.px).margin(bottom = 12.px).backgroundColor(Palette.Outline.value()) }
        manga(".untitled") { Modifier.margin(bottom = 8.px) }
        classic { Modifier.size(32.px, 4.px).margin(topBottom = 22.px).borderRadius(2.px).backgroundColor(Palette.OnSurfaceVariant.value()) }
    }

/** `KomiSheet`: from the bottom of a phone, in the middle of a wider window. */
@Composable
fun KomiSheet(
    onDismiss: () -> Unit,
    placement: SheetPlacement = SheetPlacement.Auto,
    title: String? = null,
    titleJp: String? = null,
    footer: (@Composable (close: () -> Unit) -> Unit)? = null,
    content: @Composable (close: () -> Unit) -> Unit,
) {
    val bottom = placement == SheetPlacement.Bottom || placement == SheetPlacement.Auto && !WindowSize.isDesktop()
    Modal(onDismiss, bottom) { close ->
        Div(
            SheetPanelStyle
                .toModifier()
                .then(ScreentoneCornerStyle.toModifier())
                .thenUnless(bottom) { Modifier.classNames("center") }
                .toAttrs(),
        ) {
            if (bottom) Div(SheetHandleStyle.toModifier().thenIf(title == null) { Modifier.classNames("untitled") }.toAttrs())
            title?.let {
                Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(10.px).margin(bottom = if (isManga()) 14.px else 16.px).toAttrs()) {
                    if (isManga()) InkMarker(10, 18)
                    KomiText(it, role = TextRole.CardTitle, maxLines = 1, ellipsis = true, tag = "h2")
                    if (isManga() && titleJp != null) {
                        KomiText(titleJp, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1)
                    }
                }
            }
            Div(Modifier.minHeight(0.px).overflow { y(Overflow.Auto) }.toAttrs()) { content(close) }
            footer?.let { Div(Modifier.margin(top = if (bottom || isManga()) 16.px else 24.px).toAttrs()) { it(close) } }
        }
        if (!bottom && isManga()) {
            PlainButton(close, CloseStampStyle.toModifier().ariaLabel("Close")) { KomiIcon(Icons.Filled.Close, size = 18.px) }
        }
    }
}

val CloseStampStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Absolute)
                .top(11.px)
                .right(11.px)
                .size(38.px)
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .border(3.px, LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Surface.value())
                .hardShadow("3px")
        }
        // 44 px to touch
        cssRule("::before") { Modifier.content("").position(Position.Absolute).top((-6).px).right((-6).px).bottom((-6).px).left((-6).px) }
    }
