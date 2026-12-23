package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.Resize
import com.varabyte.kobweb.compose.css.TransformOrigin
import com.varabyte.kobweb.compose.css.Visibility
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.selectors.focus
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.js.json
import kotlinx.browser.document
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.autoFocus
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.attributes.rows
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.TextArea
import org.w3c.dom.HTMLElement
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

enum class FieldSize(
    internal val height: Int,
    internal val padding: Int,
    internal val icon: Int,
    internal val border: Double,
    internal val shadow: Int,
) {
    Sm(38, 11, 16, 2.5, 3),
    Md(46, 12, 19, 3.0, 4),
    Lg(54, 14, 21, 3.0, 5),
}

/** The label is over the box in the Manga look; in the Classic one it is in it, and rises when the field has a text. */
val TextFieldStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).minWidth(0.px) }
        manga(".disabled") { Modifier.opacity(0.5) }
    }

private const val FOCUSED = ":is(:focus-within > *)"
private const val WRONG = ":is(.wrong > *)"

val FieldLabelStyle =
    CssStyle {
        base { Modifier.margin(bottom = 7.px) }
        cssRule(" > span") { Modifier.color(Palette.Primary.value()) }
        cssRule(":is(.wrong > *) > span") { Modifier.color(Palette.Error.value()) }
        classic {
            Modifier
                .position(Position.Absolute)
                .zIndex(1)
                .top(0.px)
                .left(16.px)
                .margin(0.px)
                .height(56.px)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .pointerEvents(PointerEvents.None)
                .color(Palette.OnSurfaceVariant.value())
                .transformOrigin(TransformOrigin.TopLeft)
                .transition(*Motion.Default.on("translate", "scale"))
                .styleModifier {
                    // The label is written at the size it has in the empty field
                    property("font", "500 16px/24px var(--font-body)")
                    property("letter-spacing", "0")
                    property("text-transform", "none")
                }
        }
        classic(" > span") { Modifier.color(Color.currentColor) }
        classic(":is(.raised, :focus-within > *)") {
            Modifier.scale(0.75).styleModifier { property("translate", "0 -5px") }
        }
        classic(FOCUSED) { Modifier.color(Palette.Primary.value()) }
        classic(WRONG) { Modifier.color(Palette.Error.value()) }
    }

val FieldBoxStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Relative)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .cursor(Cursor.Text)
        }
        cssRule(".multiline") { Modifier.alignItems(AlignItems.FlexStart) }
        manga {
            Modifier
                .gap(9.px)
                .border(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Surface.value())
                .hardShadow(InkShadow.value().toString())
        }
        manga(FOCUSED) { Modifier.styleModifier { property("box-shadow", "${InkShadow.value()} ${InkShadow.value()} 0 ${Palette.Primary.value()}") } }
        manga(WRONG) {
            Modifier
                .border { color(Palette.Error.value()) }
                .styleModifier { property("box-shadow", "${InkShadow.value()} ${InkShadow.value()} 0 ${Palette.Error.value()}") }
        }
        manga(":is(.disabled > *)") { Modifier.backgroundColor(Palette.SurfaceVariant.value()).hardShadow("0px") }
        classic {
            Modifier
                .minHeight(56.px)
                .borderRadius(28.px)
                .backgroundColor(Material.SurfaceContainerHighest.value())
                .styleModifier { property("box-shadow", "inset 0 0 0 0 ${Palette.Primary.value()}") }
                .transition(*Motion.Bouncy.on("box-shadow"), *Motion.FastEffects.on("background-color"))
        }
        classic(".multiline") { Modifier.borderRadius(16.px) }
        classic(FOCUSED) { Modifier.styleModifier { property("box-shadow", "inset 0 0 0 2px ${Palette.Primary.value()}") } }
        classic(WRONG) { Modifier.styleModifier { property("box-shadow", "inset 0 0 0 2px ${Palette.Error.value()}") } }
        classic(":is(.disabled > *)") { Modifier.backgroundColor(Palette.DisabledContainer.value()) }
    }

/** The icon before the text, of the color of the field's state. */
val FieldIconStyle =
    CssStyle {
        base { Modifier.color(Palette.OnSurface.value()) }
        cssRule(":is(:focus-within > * > *)") { Modifier.color(Palette.Primary.value()) }
        cssRule(":is(.wrong > * > *)") { Modifier.color(Palette.Error.value()) }
        classic { Modifier.size(24.px).margin(leftRight = 12.px).color(Palette.OnSurfaceVariant.value()) }
        classic(":is(:focus-within > * > *)") { Modifier.color(Palette.Primary.value()) }
        classic(":is(.wrong > * > *)") { Modifier.color(Palette.Error.value()) }
    }

val FieldInputStyle =
    CssStyle {
        base {
            Modifier
                .flex(1, 1, 0.px)
                .width(100.percent)
                .minWidth(0.px)
                .margin(0.px)
                .padding(0.px)
                .border(0.px)
                .borderRadius(0.px)
                .outline(0.px, LineStyle.None, Colors.Transparent)
                .backgroundColor(Colors.Transparent)
                .color(Palette.OnSurface.value())
                .resize(Resize.None)
                .styleModifier {
                    property("appearance", "none")
                    property("caret-color", Palette.Primary.value())
                    property("text-box", "normal") // an input shows the whole line
                    property("text-overflow", "ellipsis")
                    property("field-sizing", "content") // a text area grows with its text
                }
        }
        cssRule("::placeholder") { Modifier.color(Palette.OnSurfaceVariant.value()).opacity(1) }
        // The browser's own buttons: the field has its own
        cssRule("::-webkit-search-cancel-button") { Modifier.display(DisplayStyle.None) }
        classic { Modifier.padding(16.px) }
        classic(".labelled") { Modifier.padding(top = 24.px, leftRight = 16.px, bottom = 8.px) }
        classic(".after-icon") { Modifier.padding { left(4.px) } }
        // The label is where the placeholder would be, until it rises
        classic(".labelled:not(:focus)::placeholder") { Modifier.opacity(0) }
        classic(":disabled") { Modifier.color(Palette.DisabledContent.value()) }
    }

val FieldClearStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Grid).placeItems(AlignItems.Center, JustifyItems.Center).flexShrink(0) }
        manga { Modifier.border(2.px, LineStyle.Solid, Palette.Outline.value()).backgroundColor(Palette.Background.value()).color(Palette.OnSurface.value()) }
        manga(".empty") { Modifier.display(DisplayStyle.None) }
        classic {
            Modifier
                .size(40.px)
                .margin(4.px)
                .borderRadius(999.px)
                .color(Palette.OnSurfaceVariant.value())
                .transition(*Motion.Bouncy.on("scale"), *Motion.FastEffects.on("opacity"))
        }
        classic(".empty") { Modifier.width(0.px).margin(0.px).scale(0).opacity(0).visibility(Visibility.Hidden) }
    }

private var lastFieldId = 0

/** `KomiTextField`. [onClear] adds a button that empties it; [onCommit] is the Enter key. */
@Composable
fun KomiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    helper: String? = null,
    error: String? = null,
    placeholder: String? = null,
    leadingIcon: IconData? = null,
    onClear: (() -> Unit)? = null,
    multiline: Boolean = false,
    rows: Int = 4,
    required: Boolean = false,
    size: FieldSize = FieldSize.Md,
    enabled: Boolean = true,
    password: Boolean = false,
    autoFocus: Boolean = false,
    type: InputType<String> = InputType.Text,
    onCommit: (() -> Unit)? = null,
) {
    val id = remember { "field-${++lastFieldId}" }
    var input by remember { mutableStateOf<HTMLElement?>(null) }
    var visible by remember { mutableStateOf(false) }
    val typed = remember { arrayOf(value) }
    val supporting = error ?: helper

    Div(
        TextFieldStyle
            .toModifier()
            .thenIf(error != null) { Modifier.classNames("wrong") }
            .thenUnless(enabled) { Modifier.classNames("disabled") }
            .then(modifier)
            .toAttrs(),
    ) {
        label?.let {
            val look = FieldLabelStyle.toModifier().classNames(TextRole.Overline.cssClass).thenIf(value.isNotEmpty()) { Modifier.classNames("raised") }
            Label(id, look.thenIf(leadingIcon != null) { Modifier.margin { left(36.px) } }.toAttrs()) {
                Text(it)
                if (required) Span { Text(if (isManga()) "*" else " *") }
            }
        }
        Div(
            FieldBoxStyle
                .toModifier()
                .thenIf(multiline) { Modifier.classNames("multiline") }
                .thenIf(isManga()) {
                    Modifier
                        .setVariable(BorderWidth, stroke(size.border))
                        .setVariable(InkShadow, size.shadow.px)
                        .then(if (multiline) Modifier.innerPadding(10, 10) else Modifier.minHeight(size.height.px).innerPadding(leftRight = size.padding, top = 0))
                }.toAttrs { onClick { input?.focus() } },
        ) {
            leadingIcon?.let { KomiIcon(it, FieldIconStyle.toModifier(), size = if (isManga()) size.icon.px else null) }
            val look =
                FieldInputStyle
                    .toModifier()
                    .classNames(TextRole.Reading.cssClass)
                    .thenIf(label != null) { Modifier.classNames("labelled") }
                    .thenIf(leadingIcon != null) { Modifier.classNames("after-icon") }
                    .attrsModifier {
                        id(id)
                        placeholder?.let { attr("placeholder", it) }
                        if (label == null && placeholder != null) attr("aria-label", placeholder)
                        if (!enabled) attr("disabled", "")
                        if (required) attr("aria-required", "true")
                        if (error != null) attr("aria-invalid", "true")
                        if (supporting != null) attr("aria-describedby", "$id-help")
                        ref {
                            input = it as HTMLElement
                            if (autoFocus) it.asDynamic().focus(json("preventScroll" to true))
                            onDispose { input = null }
                        }
                    }
            if (multiline) {
                val padding = if (isManga()) 0 else 29
                TextArea(attrs = look.toAttrs {
                    defaultValue(value)
                    style { property("min-height", "calc(${rows}lh + ${padding}px)") } // `field-sizing` makes the browser forget its rows
                    onInput {
                        typed[0] = it.value
                        onValueChange(it.value)
                    }
                })
            } else {
                Input(if (password && !visible) InputType.Password else type, look.toAttrs {
                    defaultValue(value)
                    if (password) attr("autocomplete", "off")
                    if (password || type != InputType.Text) attr("spellcheck", "false")
                    onInput {
                        typed[0] = it.value
                        onValueChange(it.value)
                    }
                    onKeyDown { if (it.key == "Enter" && !it.isComposing) onCommit?.invoke() }
                })
            }
            when {
                password -> PasswordToggle(visible, size) { visible = !visible }
                onClear != null -> ClearButton(shown = enabled && value.isNotEmpty(), size) {
                    onClear()
                    input?.focus()
                }
            }
        }
        supporting?.let {
            KomiText(
                it,
                Modifier.margin(top = 6.px).thenUnless(isManga()) { Modifier.margin(top = 4.px, leftRight = 16.px) }.attrsModifier { id("$id-help") },
                TextRole.Caption,
                (if (error != null) Palette.Error else Palette.OnSurfaceVariant).value(),
                tag = "p",
            )
        }
    }
    // The field keeps its own text: written at each letter, the caret would jump to its end
    LaunchedEffect(input, value) {
        val field = input.asDynamic() ?: return@LaunchedEffect
        if (field.value != value) field.value = value
        // A text that comes while the field has the focus, from the address: the browser leaves the caret at its start
        if (value != typed[0] && document.activeElement == input) field.setSelectionRange(value.length, value.length)
        typed[0] = value
    }
}

@Composable
private fun ClearButton(
    shown: Boolean,
    size: FieldSize,
    onClick: () -> Unit,
) {
    val manga = isManga()
    PlainButton(
        onClick,
        FieldClearStyle
            .toModifier()
            .thenIf(manga) { Modifier.size((size.icon + 7).px) }
            .thenUnless(shown) { Modifier.classNames("empty") }
            .then(RippleStyle.toModifier())
            .ariaLabel(stringResource(Texts.clear)),
    ) {
        if (manga) KomiIcon(Icons.Filled.Close, size = (size.icon - 5).px) else KomiIcon(Icons.Rounded.Cancel)
    }
}

@Composable
private fun PasswordToggle(
    visible: Boolean,
    size: FieldSize,
    onClick: () -> Unit,
) {
    val manga = isManga()
    val look = if (manga) FieldIconStyle.toModifier() else FieldClearStyle.toModifier().then(RippleStyle.toModifier())
    PlainButton(onClick, look.ariaLabel(stringResource(if (visible) Texts.hide_password else Texts.show_password))) {
        if (manga) {
            KomiIcon(if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, size = size.icon.px)
        } else {
            KomiIcon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility)
        }
    }
}
