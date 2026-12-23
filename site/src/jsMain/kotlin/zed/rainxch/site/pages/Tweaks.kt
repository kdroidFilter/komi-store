package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.functions.clamp
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.navigation.UpdateHistoryMode
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.document
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Footer
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Nav
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.texts.getString
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.components.ActionLink
import zed.rainxch.site.components.BorderWidth
import zed.rainxch.site.components.GridPaperStyle
import zed.rainxch.site.components.KomiDrillRow
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiListContainer
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.ToastTone
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.hardShadow
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.rememberBack
import zed.rainxch.site.components.stroke
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.pages.details.ContentWidthShare
import zed.rainxch.site.pages.tweaks.ConnectivitySection
import zed.rainxch.site.pages.tweaks.FeedbackDialog
import zed.rainxch.site.pages.tweaks.Kicker
import zed.rainxch.site.pages.tweaks.LookSection
import zed.rainxch.site.pages.tweaks.PrivacySection
import zed.rainxch.site.pages.tweaks.SettingsLanguageSheet
import zed.rainxch.site.pages.tweaks.SettingsSectionHead
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.tweaks.presentation.TweaksAction
import zed.rainxch.tweaks.presentation.TweaksEvent
import zed.rainxch.tweaks.presentation.TweaksViewModel
import zed.rainxch.tweaks.presentation.components.desktop.DesktopSection
import zed.rainxch.tweaks.presentation.components.shell.TweaksDecorSlot

/** `TweaksRoot` in the app. On a computer, each section has its address: `?section=privacy`. */
@Page
@Composable
fun TweaksPage() {
    val viewModel = siteViewModel<TweaksViewModel>()
    val state by viewModel.state.collectAsState()
    val onAction = viewModel::onAction
    val ctx = rememberPageContext()
    val asked = ctx.route.queryParams["section"]
    val section = DesktopSection.entries.find { it.name.lowercase() == asked } ?: DesktopSection.LOOK

    ObserveEvents(viewModel.events) { event -> tell(event) }

    val title = stringResource(Texts.tweaks_title)
    if (WindowSize.isDesktop()) {
        LaunchedEffect(title) { document.title = "$title | Komi Store" }
        Div(Modifier.display(DisplayStyle.Flex).toAttrs()) {
            SettingsNav(section)
            Div(GridPaperStyle.toModifier().flex(1, 1, 0.px).minWidth(0.px).minHeight(100.vh).toAttrs()) {
                Div(SettingsColumnStyle.toModifier().maxWidth(680.px).padding(topBottom = 20.px, leftRight = 28.px).toAttrs()) {
                    when (section) {
                        DesktopSection.LOOK -> LookSection(state, onAction)
                        DesktopSection.CONNECTIVITY -> ConnectivitySection(state, onAction)
                        DesktopSection.PRIVACY -> PrivacySection(state, onAction)
                        DesktopSection.APP -> AppSection(onAction)
                    }
                }
            }
        }
    } else {
        Screen("$title | Komi Store", { KomiTopBar(title, TweaksDecorSlot.Settings.mangaKicker, backTo = SiteRoutes.PROFILE) }, screentone = true) {
            Div(SettingsColumnStyle.toModifier().padding(top = 4.px, leftRight = 16.px, bottom = 18.px).toAttrs()) {
                LookSection(state, onAction)
                ConnectivitySection(state, onAction)
                PrivacySection(state, onAction)
                AppSection(onAction)
                Kicker(TweaksDecorSlot.Footer, Modifier.margin(top = 10.px).textAlign(TextAlign.Center))
            }
        }
    }

    if (state.isLanguageSheetVisible) {
        SettingsLanguageSheet(
            stringResource(Texts.select_language),
            state.languagePickerOptions,
            state.selectedAppLanguage,
            state.languageQuery,
            onQuery = { onAction(TweaksAction.OnLanguageQueryChange(it)) },
            onSelect = { onAction(TweaksAction.OnAppLanguageSelected(it)) },
            onDismiss = { onAction(TweaksAction.OnLanguagePickerDismiss) },
            intro = stringResource(Texts.tweaks_language_intro_body),
        )
    }
    if (state.isFeedbackSheetVisible) FeedbackDialog { onAction(TweaksAction.OnFeedbackDismiss) }
}

/** The site speaks the new language at once: nothing to restart. The other events come from settings a page doesn't have. */
private suspend fun tell(event: TweaksEvent) {
    val text =
        when (event) {
            TweaksEvent.OnSeenHistoryCleared -> Texts.seen_history_cleared
            TweaksEvent.OnTranslationProviderSaved -> Texts.translation_provider_saved
            TweaksEvent.OnYoudaoCredentialsSaved -> Texts.translation_youdao_saved
            TweaksEvent.OnLibreTranslateCredentialsSaved -> Texts.translation_libre_saved
            TweaksEvent.OnDeeplCredentialsSaved -> Texts.translation_deepl_saved
            TweaksEvent.OnMicrosoftTranslatorCredentialsSaved -> Texts.translation_microsoft_saved
            else -> return
        }
    Toasts.show(getString(text), if (event == TweaksEvent.OnSeenHistoryCleared) ToastTone.Info else ToastTone.Success)
}

val SettingsColumnStyle =
    CssStyle.base {
        Modifier
            .position(Position.Relative)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(12.px)
            .maxWidth(clamp(480.px, ContentWidthShare.value(), 1600.px))
            .margin(leftRight = autoLength)
    }

@Composable
private fun AppSection(onAction: (TweaksAction) -> Unit) {
    SettingsSectionHead(DesktopSection.APP)
    KomiListContainer {
        KomiDrillRow(stringResource(Texts.tweaks_entry_feedback), stringResource(Texts.feedback_hub_subtitle)) { onAction(TweaksAction.OnFeedbackClick) }
    }
}

val SettingsNavStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Sticky)
                .top(0.px)
                .width(230.px)
                .height(100.vh)
                .flexShrink(0)
                .padding(topBottom = 18.px, leftRight = 12.px)
                .backgroundColor(Palette.Surface.value())
        }
        manga { Modifier.padding { right(9.px) }.borderRight(3.px, LineStyle.Solid, Palette.Outline.value()) }
        classic { Modifier.padding { right(11.px) }.borderRight(1.px, LineStyle.Solid, Palette.OutlineVariant.value()) }
    }

val SettingsNavRowStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .justifyContent(JustifyContent.SpaceBetween)
                .gap(8.px)
                .height(40.px)
                .margin(bottom = 6.px)
                .padding(leftRight = 11.px)
                .color(Palette.OnSurface.value())
        }
        cssRule("[aria-current]") { Modifier.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
        manga("[aria-current]") {
            Modifier
                .setVariable(BorderWidth, stroke(2.5))
                .border(BorderWidth.value(), LineStyle.Solid, Palette.Outline.value())
                .innerPadding(leftRight = 11)
                .hardShadow("3px")
        }
        classic { Modifier.borderRadius(12.px) }
    }

/** The sections, beside the one that is open. */
@Composable
private fun SettingsNav(section: DesktopSection) {
    val router = rememberPageContext().router
    Nav(SettingsNavStyle.toModifier().ariaLabel(stringResource(Texts.tweaks_title)).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(10.px).toAttrs()) {
            KomiIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Texts.navigate_back), rememberBack(SiteRoutes.PROFILE))
            KomiText(stringResource(Texts.tweaks_title), role = TextRole.ScreenTitle, maxLines = 1, tag = "h1")
        }
        Kicker(TweaksDecorSlot.SettingsNavTitle, Modifier.margin(left = 6.px, bottom = 14.px))
        DesktopSection.entries.forEach { entry ->
            val address = "${SiteRoutes.TWEAKS}?section=${entry.name.lowercase()}"
            ActionLink(
                address,
                { router.navigateTo(address, UpdateHistoryMode.REPLACE) },
                SettingsNavRowStyle.toModifier().then(RippleStyle.toModifier()).thenIf(entry == section) { Modifier.attrsModifier { attr("aria-current", "page") } },
            ) {
                KomiText(stringResource(entry.label), Modifier.minWidth(0.px), TextRole.Label, maxLines = 1, ellipsis = true, tag = "span")
                if (isManga()) {
                    KomiText(entry.slot.mangaKicker, role = TextRole.Caption, color = if (entry == section) null else Palette.OnSurfaceVariant.value(), maxLines = 1, tag = "span")
                }
            }
        }
    }
}
