package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.css.*
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga

enum class IconButtonSize(
    internal val box: Int,
    internal val icon: Int,
    internal val shadow: Int,
    internal val border: Double,
) {
    Sm(34, 18, 3, 1.5),
    Md(42, 20, 4, 2.5),
    Lg(48, 22, 4, 2.5),
}

/** The target of the pointer, never under 44 px, around the face of the button. */
@CssLayer("component-styles")
val IconButtonStyle =
    CssStyle.base {
        Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center).flexShrink(0)
    }

@Composable
fun KomiIconButton(
    icon: IconData,
    label: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Tonal,
    size: IconButtonSize = IconButtonSize.Md,
    enabled: Boolean = true,
    href: String? = null,
) {
    val box = if (isManga()) size.box else maxOf(size.box, 44)
    val face = buttonColors(variant, size.shadow, size.border).size(box.px).ariaLabel(label)
    val target = IconButtonStyle.toModifier().size(maxOf(size.box, 44).px)
    Tooltip(label, target.then(modifier)) {
        when {
            href == null -> PlainButton(onClick, face, enabled) { KomiIcon(icon, size = size.icon.px) }
            "://" in href -> ExternalLink(href, face) { KomiIcon(icon, size = size.icon.px) }
            else -> SiteLink(href, face) { KomiIcon(icon, size = size.icon.px) }
        }
    }
}

@CssLayer("component-styles")
val SoftIconButtonStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .justifyContent(JustifyContent.Center)
                .color(Palette.OnSurfaceVariant.value())
                .border(1.px, LineStyle.Solid, Palette.OutlineVariant.value())
        }
        cssRule(".accent") { Modifier.border(0.px).color(Palette.Primary.value()).backgroundColor(Palette.PrimaryTint.value()) }
        classic { Modifier.borderRadius(12.px) }
        cssRule(":disabled") { Modifier.opacity(0.38) }
    }

@Composable
fun KomiSoftIconButton(
    icon: IconData,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    enabled: Boolean = true,
    size: Int = 40,
) {
    Tooltip(label, IconButtonStyle.toModifier().size(maxOf(size, 48).px).then(modifier)) {
        PlainButton(
            onClick,
            SoftIconButtonStyle.toModifier().then(RippleStyle.toModifier()).size(size.px).ariaLabel(label).thenIf(accent) { Modifier.classNames("accent") },
            enabled,
        ) { KomiIcon(icon, size = (size / 2).px) }
    }
}
