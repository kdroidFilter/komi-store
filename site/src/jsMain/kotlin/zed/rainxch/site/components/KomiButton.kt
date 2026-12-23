package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.Spring
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

enum class ButtonVariant { Primary, Tonal, Outline, Text, Destructive }

enum class ButtonSize(
    internal val height: Int,
    internal val padding: Int,
    internal val role: TextRole,
    internal val icon: Int,
    internal val gap: Int,
    internal val shadow: Int,
    internal val border: Double,
) {
    Sm(34, 14, TextRole.LabelSmall, 15, 7, 3, 1.5),
    Md(44, 20, TextRole.Label, 18, 9, 4, 2.5),
    Lg(54, 26, TextRole.LabelLarge, 22, 10, 5, 3.0),
}

/** What the buttons with a label and the ones with an icon share: the colors of each variant. */
@CssLayer("component-styles")
val ButtonColorsStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center).flexShrink(0) }
        cssRule(".primary") { Modifier.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
        cssRule(".tonal") { Modifier.backgroundColor(Palette.SurfaceVariant.value()).color(Palette.OnSurface.value()) }
        cssRule(".destructive") { Modifier.backgroundColor(Palette.Error.value()).color(Palette.OnError.value()) }
        manga {
            Modifier.border(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value())
        }
        manga(".outline") { Modifier.border { color(Color.currentColor) } }
        manga(".text") { Modifier.setVariable(BorderWidth, 0.px) }
        manga(":disabled") { Modifier.opacity(0.45) }
        // The app fades the face and the shadow apart: the shadow, which CSS cuts under the face, darkens it
        manga(":is(.primary, .tonal, .destructive):disabled") {
            val shadow = Palette.Shadow.value().faded(35.5)
            Modifier.opacity(0.7).styleModifier {
                property("background-image", "linear-gradient($shadow, $shadow)")
                property("background-origin", "border-box")
                property("box-shadow", "${InkShadow.value()} ${InkShadow.value()} 0 ${Palette.Shadow.value().faded(64.5)}")
            }
        }
        manga(":is(.primary, .tonal, .destructive):disabled > *") { Modifier.opacity(0.645) }
        // Without a face of its own, the button only goes down a pixel
        manga(":is(.outline, .text)") { Modifier.transition(*Motion.Default.on("translate")) }
        manga(":is(.outline, .text):not(:disabled):active") { Modifier.styleModifier { property("translate", "0 1px") } }

        classic { Modifier.setVariable(BorderWidth, 0.px).borderRadius(999.px).transition(*ClassicPress.on("border-radius")) }
        classic(":not(:disabled):active") { Modifier.borderRadius(8.px) }
        classic(".tonal") { Modifier.backgroundColor(Material.SecondaryContainer.value()).color(Material.OnSecondaryContainer.value()) }
        classic(".outline") {
            Modifier
                .setVariable(BorderWidth, 1.px)
                .border(1.px, LineStyle.Solid, Palette.OutlineVariant.value())
                .color(Palette.OnSurfaceVariant.value())
        }
        classic(".text") { Modifier.color(Palette.Primary.value()) }
        classic(":disabled") {
            Modifier.backgroundColor(Palette.DisabledContainer.value().faded(83)).color(Palette.DisabledContent.value())
        }
        classic(":is(.outline, .text):disabled") { Modifier.backgroundColor(Colors.Transparent) }
    }

/** The corners of Material's Expressive buttons when they are pressed. */
private val ClassicPress = Spring(stiffness = 800.0, damping = 0.6)

@Composable
internal fun buttonColors(
    variant: ButtonVariant,
    shadow: Int,
    border: Double,
): Modifier {
    val stamped = variant != ButtonVariant.Outline && variant != ButtonVariant.Text
    return ButtonColorsStyle
        .toModifier()
        .classNames(variant.name.lowercase())
        .then(RippleStyle.toModifier())
        .thenIf(variant != ButtonVariant.Text && isManga()) { Modifier.setVariable(BorderWidth, stroke(border)) }
        .thenIf(stamped) { InkPressStyle.toModifier().ink(shadow.px) }
}

private val TargetMargin by StyleVariable<CSSLengthNumericValue>()

/** Material keeps 48 px around a button for the finger, and a button's least width. */
@CssLayer("component-styles")
val ButtonTargetStyle = CssStyle { classic { Modifier.minWidth(58.px).margin(topBottom = TargetMargin.value()) } }

@Composable
private fun buttonModifier(
    variant: ButtonVariant,
    size: ButtonSize,
    fullWidth: Boolean,
) = buttonColors(variant, size.shadow, size.border)
    .height(size.height.px)
    .then(ButtonTargetStyle.toModifier())
    .setVariable(TargetMargin, ((48 - size.height) / 2.0).coerceAtLeast(0.0).px)
    .maxWidth(100.percent)
    .innerPadding(leftRight = size.padding, top = 0)
    .gap(size.gap.px)
    .thenIf(fullWidth) { Modifier.width(100.percent) }

@Composable
fun KomiButton(
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: IconData? = null,
    trailingIcon: IconData? = null,
) {
    PlainButton(onClick, buttonModifier(variant, size, fullWidth).then(modifier), enabled && !loading) {
        ButtonContent(label, size, loading, leadingIcon, trailingIcon)
    }
}

/** A button that leads somewhere: a page of the site, or [external]ly another one, or a file to download. */
@Composable
fun KomiLinkButton(
    href: String,
    label: String,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    size: ButtonSize = ButtonSize.Md,
    external: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: IconData? = null,
    trailingIcon: IconData? = null,
) {
    val look = buttonModifier(variant, size, fullWidth).then(modifier)
    if (external) {
        ExternalLink(href, look) { ButtonContent(label, size, false, leadingIcon, trailingIcon) }
    } else {
        SiteLink(href, look) { ButtonContent(label, size, false, leadingIcon, trailingIcon) }
    }
}

@Composable
private fun ButtonContent(
    label: String,
    size: ButtonSize,
    loading: Boolean,
    leadingIcon: IconData?,
    trailingIcon: IconData?,
) {
    if (loading) {
        CircularProgress(size.icon.px, strokeWidth = 2.0, color = Color.currentColor)
    } else if (leadingIcon != null) {
        KomiIcon(leadingIcon, size = size.icon.px)
    }
    KomiText(label, role = size.role, maxLines = 1, ellipsis = true, tag = "span")
    if (trailingIcon != null && !loading) KomiIcon(trailingIcon, size = size.icon.px)
}
