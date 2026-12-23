package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Visibility
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Li
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.components.BorderWidth
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.InkMarker
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiListRow
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.RowChevron
import zed.rainxch.site.components.ariaExpanded
import zed.rainxch.site.components.hardShadow
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.stroke
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on
import zed.rainxch.tweaks.presentation.components.desktop.DesktopSection
import zed.rainxch.tweaks.presentation.components.shell.TweaksDecorSlot

val SectionHeadStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(10.px).padding(top = 14.px, bottom = 12.px) }
        cssRule("::after") { Modifier.content("").flex(1, 1, 0.px).height(2.px).backgroundColor(Palette.Divider.value()) }
        classic("::after") { Modifier.height(1.px) }
    }

/** `SettingsSectionHead` */
@Composable
fun SettingsSectionHead(section: DesktopSection) {
    Div(SectionHeadStyle.toModifier().toAttrs()) {
        if (isManga()) InkMarker(11, 21)
        KomiText(stringResource(section.label), role = TextRole.SectionTitle, tag = "h2")
        Kicker(section.slot)
    }
}

/** The Japanese word beside a title of the Manga look. */
@Composable
fun Kicker(
    slot: TweaksDecorSlot,
    modifier: Modifier = Modifier,
) {
    if (isManga()) KomiText(slot.mangaKicker, modifier, TextRole.Caption, Palette.OnSurfaceVariant.value(), maxLines = 1, tag = "span")
}

val ValuePillStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).height(32.px).flexShrink(0) }
        manga {
            Modifier
                .setVariable(BorderWidth, stroke(2.5))
                .gap(8.px)
                .innerPadding(leftRight = 11)
                .border(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Surface.value())
                .hardShadow("2px")
        }
        classic { Modifier.gap(6.px).padding(leftRight = 12.px).borderRadius(12.px).backgroundColor(Palette.SurfaceContainerHigh.value()) }
        classic(" > :last-child") { Modifier.color(Palette.OnSurfaceVariant.value()) }
    }

/** `SettingsValuePill`: what is chosen now, in a row that opens the choice. */
@Composable
fun SettingsValuePill(value: String) {
    Div(ValuePillStyle.toModifier().toAttrs()) {
        KomiText(value, role = TextRole.Label, color = Palette.OnSurface.value(), maxLines = 1)
        KomiIcon(Icons.Filled.KeyboardArrowDown, size = 16.px)
    }
}

val FoldStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Grid)
                .gridTemplateRows { size(1.fr) }
                .transition(*Motion.Default.on("grid-template-rows", "visibility"))
        }
        cssRule(".folded") { Modifier.gridTemplateRows { size(0.fr) }.visibility(Visibility.Hidden) }
        cssRule(" > *") { Modifier.minHeight(0.px).minWidth(0.px).overflow(Overflow.Clip).styleModifier { property("overflow-clip-margin", "6px") } }
        cssRule(".folded > *") { Modifier.styleModifier { property("overflow-clip-margin", "0px") } }
    }

/** `SettingsExpandableRow`: what the row hides opens under it. */
@Composable
fun SettingsExpandableRow(
    title: String,
    subtitle: String?,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    KomiListRow(title, subtitle, onClick = onToggle, modifier = Modifier.ariaExpanded(expanded)) {
        RowChevron(Modifier.rotate(if (expanded) 90.deg else 0.deg))
    }
    Li(FoldStyle.toModifier().thenUnless(expanded) { Modifier.classNames("folded") }.toAttrs()) {
        Div { Div(Modifier.padding(leftRight = if (isManga()) 12.px else 15.px, bottom = 15.px).toAttrs()) { content() } }
    }
}
