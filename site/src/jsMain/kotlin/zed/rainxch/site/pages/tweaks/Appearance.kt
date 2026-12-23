package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.domain.model.appearance.AccentId
import zed.rainxch.core.domain.model.appearance.AppPersonality
import zed.rainxch.core.domain.model.appearance.ContentWidth
import zed.rainxch.core.domain.model.appearance.MangaPaperId
import zed.rainxch.core.domain.model.settings.AppLanguages
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiListContainer
import zed.rainxch.site.components.KomiListRow
import zed.rainxch.site.components.KomiSegmented
import zed.rainxch.site.components.KomiSwitch
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.Tooltip
import zed.rainxch.site.components.ariaPressed
import zed.rainxch.site.components.stroke
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.LocalLook
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.tweaks.presentation.TweaksAction
import zed.rainxch.tweaks.presentation.TweaksState
import zed.rainxch.tweaks.presentation.components.desktop.DesktopSection
import zed.rainxch.tweaks.presentation.components.shell.TweaksDecorSlot
import zed.rainxch.tweaks.presentation.utils.AccentOrder
import zed.rainxch.tweaks.presentation.utils.ModeChoice
import zed.rainxch.tweaks.presentation.utils.label as labelKey
import zed.rainxch.tweaks.presentation.utils.modeChoice
import zed.rainxch.tweaks.presentation.utils.showsAmoledToggle

/** `lookAndFeelSection` */
@Composable
fun LookSection(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    SettingsSectionHead(DesktopSection.LOOK)
    KomiListContainer {
        Li(HeadlineStyle.toModifier().toAttrs()) {
            HeadlineLabel("Personality", TweaksDecorSlot.Personality)
            Div(Modifier.display(DisplayStyle.Flex).gap(12.px).margin(top = 11.px, bottom = 18.px).toAttrs()) {
                AppPersonality.entries.forEach { personality ->
                    PersonalityTile(personality, personality == state.selectedPersonality) { onAction(TweaksAction.OnPersonalitySelected(personality)) }
                }
            }
            HeadlineLabel("Accent", TweaksDecorSlot.Accent)
            Div(Modifier.display(DisplayStyle.Flex).gap(10.px).margin(top = 10.px).toAttrs()) {
                // The wallpaper's accent, from an app's settings, is drawn as Crimson
                val picked = LocalLook.current.accent
                AccentOrder.forEach { accent -> AccentSwatch(accent, accent == picked) { onAction(TweaksAction.OnAccentSelected(accent)) } }
            }
        }
    }
    KomiListContainer {
        when (state.selectedPersonality) {
            AppPersonality.MANGA ->
                Choice(
                    Texts.appearance_section_paper,
                    state.mangaPaper,
                    listOf(MangaPaperId.DAY to Texts.paper_day, MangaPaperId.NIGHT to Texts.paper_night, MangaPaperId.NORD to Texts.paper_nord),
                ) { onAction(TweaksAction.OnMangaPaperSelected(it)) }

            AppPersonality.CLASSIC -> {
                Choice(
                    Texts.appearance_section_mode,
                    state.modeChoice,
                    listOf(ModeChoice.LIGHT to Texts.theme_light, ModeChoice.DARK to Texts.theme_dark, ModeChoice.SYSTEM to Texts.theme_system),
                ) { onAction(TweaksAction.OnDarkThemeChange(it.isDark)) }
                if (state.showsAmoledToggle) {
                    KomiListRow(stringResource(Texts.amoled_black_theme), stringResource(Texts.amoled_black_description)) {
                        KomiSwitch(state.isAmoledThemeEnabled, { onAction(TweaksAction.OnAmoledThemeToggled(it)) }, stringResource(Texts.amoled_black_theme))
                    }
                }
            }
        }
        Choice(
            Texts.repo_layout_title,
            state.isRepoGridLayout,
            listOf(false to Texts.repo_layout_list, true to Texts.repo_layout_grid),
        ) { onAction(TweaksAction.OnRepoLayoutSelected(it)) }
        if (WindowSize.isDesktop()) {
            Choice(
                Texts.content_width_title,
                state.contentWidth,
                listOf(
                    ContentWidth.COMPACT to Texts.content_width_compact,
                    ContentWidth.WIDE to Texts.content_width_wide,
                    ContentWidth.EXTRA_WIDE to Texts.content_width_extra_wide,
                ),
                stringResource(Texts.content_width_description),
            ) { onAction(TweaksAction.OnContentWidthSelected(it)) }
        }
    }
    KomiListContainer {
        val language = AppLanguages.ALL.find { it.tag == state.selectedAppLanguage }?.displayName ?: stringResource(Texts.language_follow_system)
        KomiListRow(stringResource(Texts.select_language), language, onClick = { onAction(TweaksAction.OnLanguagePickerOpen) }) { SettingsValuePill(language) }
    }
}

val HeadlineStyle =
    CssStyle {
        base { Modifier.padding(top = 16.px, leftRight = 15.px, bottom = 17.px) }
        manga { Modifier.padding(top = 13.px, leftRight = 12.px, bottom = 14.px) }
    }

@Composable
private fun HeadlineLabel(
    title: String,
    slot: TweaksDecorSlot,
) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(6.px).toAttrs()) {
        KomiText(title, role = TextRole.Stamp, color = Palette.OnSurfaceVariant.value(), tag = "h3")
        Kicker(slot)
    }
}

/** A setting whose few values are side by side. */
@Composable
private fun <T> Choice(
    title: TextKey,
    selected: T,
    values: List<Pair<T, TextKey>>,
    description: String? = null,
    onSelect: (T) -> Unit,
) {
    KomiListRow(stringResource(title), description) {
        KomiSegmented(selected, values.map { (value, label) -> value to stringResource(label) }, onSelect, stringResource(title))
    }
}

val SwatchStyle =
    CssStyle {
        base {
            Modifier
                .size(40.px)
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .backgroundColor(Palette.Primary.value())
                .color(Palette.OnPrimary.value())
        }
        manga { Modifier.border(stroke(2.5), LineStyle.Solid, SwatchLine.value()) }
        manga(".selected") { Modifier.styleModifier { property("box-shadow", "3px 3px 0 ${SwatchShadow.value()}") } }
        classic { Modifier.border(stroke(1.5), LineStyle.Solid, SwatchLine.value()).borderRadius(50.percent) }
        classic(".selected") { Modifier.border(stroke(2.5), LineStyle.Solid, SwatchRing.value()) }
    }

/** The colors of the look around the swatches, which have the ones of their accent. */
val SwatchLine by StyleVariable<CSSColorValue>()
val SwatchRing by StyleVariable<CSSColorValue>()
val SwatchShadow by StyleVariable<CSSColorValue>()

@Composable
private fun AccentSwatch(
    accent: AccentId,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val label = stringResource(accent.labelKey)
    val look = LocalLook.current
    val manga = isManga()
    val mono = manga && accent == AccentId.MONO
    Tooltip(
        label,
        Modifier
            .setVariable(SwatchLine, Palette.Outline.value())
            .setVariable(SwatchRing, Palette.Primary.value())
            .setVariable(SwatchShadow, Palette.Shadow.value()),
    ) {
        PlainButton(
            onClick,
            SwatchStyle
                .toModifier()
                .thenIf(selected) { Modifier.classNames("selected") }
                .ariaPressed(selected)
                .ariaLabel(label)
                .thenUnless(mono) {
                    // The colors of the accent, in the page's look; the Manga ones are the same on every paper
                    Modifier.attrsModifier {
                        attr("data-personality", look.personality.name.lowercase())
                        attr("data-paper", if (manga) "day" else look.paper)
                        attr("data-accent", accent.name.lowercase())
                    }
                }.thenIf(mono) {
                    Modifier.color(Palette.Background.value()).styleModifier {
                        property("background", "linear-gradient(135deg, ${Palette.OnSurface.value()} 50%, ${Palette.Surface.value()} 50%) border-box")
                    }
                },
        ) { if (selected) KomiIcon(Icons.Filled.Check, size = 18.px) }
    }
}
