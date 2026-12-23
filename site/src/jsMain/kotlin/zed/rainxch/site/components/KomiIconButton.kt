package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.css.*
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.theme.Motion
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

/** A button of the Classic floating bar. */
@CssLayer("component-styles")
val BarButtonStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Grid).placeItems(AlignItems.Center, JustifyItems.Center).borderRadius(50.percent) }
        cssRule(":disabled") { Modifier.opacity(0.38) }
    }

val CloseMarkKeyframes = Keyframes { from { Modifier.scale(0) } }

val CloseMarkStyle =
    CssStyle.base { Modifier.animation(CloseMarkKeyframes.toAnimation(Motion.Bouncy.duration, Motion.Bouncy.animationEasing)) }

/** [href]: a page of the site, or another site's. */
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
    val inBar = LocalInBar.current
    val box = if (inBar) 48 else if (isManga()) size.box else maxOf(size.box, 44)
    val face =
        (if (inBar) BarButtonStyle.toModifier().then(RippleStyle.toModifier()) else buttonColors(variant, size.shadow, size.border))
            .size(box.px)
            .ariaLabel(label)
    val target = IconButtonStyle.toModifier().size(maxOf(box, 44).px)
    val content = @Composable {
        if (inBar && LocalMenuOpen.current) {
            KomiIcon(Icons.Filled.Close, CloseMarkStyle.toModifier(), 24.px)
        } else {
            KomiIcon(icon, size = (if (inBar) 24 else size.icon).px)
        }
    }
    Tooltip(label, target.then(modifier)) {
        when {
            href == null -> PlainButton(onClick, face, enabled) { content() }
            "://" in href -> ExternalLink(href, face) { content() }
            else -> SiteLink(href, face) { content() }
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
