package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

/** What floats over the end of a screen: it covers the pane, and lets everything through but the button. */
val FabHostStyle =
    CssStyle {
        base {
            Modifier
                .cover()
                .zIndex(5)
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .alignItems(AlignItems.FlexEnd)
                .justifyContent(JustifyContent.FlexEnd)
                .padding(16.px)
                .pointerEvents(PointerEvents.None)
        }
        cssRule(" > *") { Modifier.position(Position.Sticky).bottom(16.px).pointerEvents(PointerEvents.Auto) }
    }

val FabStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center).height(56.px).minWidth(56.px) }
        manga {
            Modifier
                .setVariable(BorderWidth, 3.px)
                .border(3.px, LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Primary.value())
                .color(Palette.OnPrimary.value())
                .hardShadow("5px")
                .transition(*Motion.Default.on("box-shadow"))
        }
        manga(":active") { Modifier.hardShadow("0px") }
        manga(".wide") { Modifier.innerPadding(leftRight = 20, top = 0).gap(10.px) }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":is([data-personality=manga] *):hover") {
            Modifier.outline(3.px, LineStyle.Solid, Palette.Primary.value()).outlineOffset(3.px)
        }
        classic {
            Modifier
                .borderRadius(16.px)
                .backgroundColor(Palette.PrimaryContainer.value())
                .color(Palette.OnPrimaryContainer.value())
                .styleModifier { property("box-shadow", "0 1px 3px 0 #0000004d, 0 4px 8px 3px #00000026") }
        }
        classic(".wide") { Modifier.padding(left = 16.px, right = 20.px).gap(12.px) }
    }

/** `KomiFab`: the main action of a screen, at its bottom end, or in the bar of the Classic look. */
@Composable
fun KomiFab(
    icon: IconData,
    label: String,
    onClick: () -> Unit,
    showLabel: Boolean = false,
) {
    when {
        !LocalInBar.current -> Div(FabHostStyle.toModifier().toAttrs()) { FabButton(icon, label, onClick, showLabel) }
        showLabel -> FabButton(icon, label, onClick, showLabel = true)
        else -> CookieButton(icon, label, onClick, Palette.PrimaryContainer.value(), Palette.OnPrimaryContainer.value())
    }
}

@Composable
private fun FabButton(
    icon: IconData,
    label: String,
    onClick: () -> Unit,
    showLabel: Boolean,
) {
    val manga = isManga()
    PlainButton(
        onClick,
        FabStyle.toModifier().thenIf(showLabel) { Modifier.classNames("wide") }.then(RippleStyle.toModifier()).ariaLabel(label),
    ) {
        KomiIcon(icon, size = (if (!showLabel) (if (manga) 26 else 24) else if (manga) 22 else 20).px)
        if (showLabel) KomiText(label, role = TextRole.LabelLarge, color = if (manga) null else Palette.OnSurface.value(), maxLines = 1, tag = "span")
    }
}
