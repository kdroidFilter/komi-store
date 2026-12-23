package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.model.settings.SupportedTranslationLanguages
import zed.rainxch.core.domain.model.settings.TranslationProvider
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.details.presentation.model.TranslationTarget
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.ChipKind
import zed.rainxch.site.components.CornerStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiChip
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiLinkButton
import zed.rainxch.site.components.KomiListContainer
import zed.rainxch.site.components.KomiListRow
import zed.rainxch.site.components.KomiSwitch
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.tweaks.presentation.TweaksAction
import zed.rainxch.tweaks.presentation.TweaksState
import zed.rainxch.tweaks.presentation.utils.label as labelKey

/** `translationSectionContent` */
@Composable
fun TranslationSettings(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    val provider = state.displayedTranslationProvider
    KomiListContainer {
        SettingsExpandableRow(
            stringResource(Texts.translation_provider_title),
            stringResource(provider.labelKey),
            state.translationProviderExpanded,
            { onAction(TweaksAction.OnTranslationProviderExpandToggle) },
        ) {
            Div(ProvidersStyle.toModifier().toAttrs()) {
                TranslationProvider.entries.forEach { entry ->
                    KomiChip(stringResource(entry.labelKey), kind = ChipKind.Filter, selected = entry == provider, onClick = {
                        onAction(TweaksAction.OnTranslationProviderSelected(entry))
                    })
                }
            }
            if (provider != TranslationProvider.GOOGLE) {
                Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(10.px).margin(top = 12.px).toAttrs()) {
                    Credentials(provider, state, onAction)
                }
            }
        }
        val auto = stringResource(Texts.translation_auto_title)
        KomiListRow(auto, stringResource(Texts.translation_auto_subtitle)) {
            KomiSwitch(state.autoTranslateEnabled, { onAction(TweaksAction.OnAutoTranslateEnabledToggle(it)) }, auto)
        }
        if (state.autoTranslateEnabled) Li(Modifier.padding(leftRight = 15.px, bottom = 15.px).toAttrs()) { TranslationTarget(state, onAction) }
    }
}

/** The providers that don't fit are reached by scrolling, with room for the shadow of the one selected. */
val ProvidersStyle =
    CssStyle.base {
        Modifier
            .display(DisplayStyle.Flex)
            .gap(8.px)
            .overflow { x(Overflow.Auto) }
            .margin(topBottom = (-3).px, leftRight = (-3).px)
            .padding(3.px)
            .styleModifier { property("scrollbar-width", "none") } // no type for `scrollbar-width`
    }

@Composable
private fun Credentials(
    provider: TranslationProvider,
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    when (provider) {
        TranslationProvider.GOOGLE -> Unit

        TranslationProvider.YOUDAO -> {
            KomiTextField(state.youdaoAppKey, { onAction(TweaksAction.OnYoudaoAppKeyChanged(it)) }, label = stringResource(Texts.translation_youdao_app_key))
            SecretField(state.youdaoAppSecret, Texts.translation_youdao_app_secret) { onAction(TweaksAction.OnYoudaoAppSecretChanged(it)) }
            SaveButton(Texts.translation_youdao_save, state.youdaoAppKey.isNotBlank() && state.youdaoAppSecret.isNotBlank()) {
                onAction(TweaksAction.OnYoudaoCredentialsSave)
            }
        }

        TranslationProvider.LIBRE_TRANSLATE -> {
            KomiTextField(
                state.libreTranslateBaseUrl,
                { onAction(TweaksAction.OnLibreTranslateBaseUrlChanged(it)) },
                label = stringResource(Texts.translation_libre_base_url),
                placeholder = "https://translate.disroot.org",
                type = InputType.Url,
            )
            SecretField(state.libreTranslateApiKey, Texts.translation_libre_api_key) { onAction(TweaksAction.OnLibreTranslateApiKeyChanged(it)) }
            SaveButton(Texts.translation_libre_save) { onAction(TweaksAction.OnLibreTranslateCredentialsSave) }
        }

        TranslationProvider.DEEPL -> {
            KeyHelp(Texts.translation_deepl_help, Texts.translation_deepl_get_free_key, "https://www.deepl.com/pro-api")
            SecretField(state.deeplAuthKey, Texts.translation_deepl_auth_key) { onAction(TweaksAction.OnDeeplAuthKeyChanged(it)) }
            SaveButton(Texts.translation_deepl_save, state.deeplAuthKey.isNotBlank()) { onAction(TweaksAction.OnDeeplCredentialsSave) }
        }

        TranslationProvider.MICROSOFT -> {
            KeyHelp(
                Texts.translation_microsoft_help,
                Texts.translation_microsoft_get_free_key,
                "https://portal.azure.com/#create/Microsoft.CognitiveServicesTextTranslation",
            )
            SecretField(state.microsoftTranslatorKey, Texts.translation_microsoft_key) { onAction(TweaksAction.OnMicrosoftTranslatorKeyChanged(it)) }
            KomiTextField(
                state.microsoftTranslatorRegion,
                { onAction(TweaksAction.OnMicrosoftTranslatorRegionChanged(it)) },
                label = stringResource(Texts.translation_microsoft_region),
                placeholder = "global",
            )
            SaveButton(Texts.translation_microsoft_save, state.microsoftTranslatorKey.isNotBlank()) {
                onAction(TweaksAction.OnMicrosoftTranslatorCredentialsSave)
            }
        }
    }
}

@Composable
private fun KeyHelp(
    help: TextKey,
    link: TextKey,
    url: String,
) {
    KomiText(stringResource(help), color = Palette.OnSurfaceVariant.value(), tag = "p")
    KomiLinkButton(url, stringResource(link), Modifier.alignSelf(AlignSelf.FlexStart), ButtonVariant.Text, ButtonSize.Sm, external = true)
}

@Composable
private fun SecretField(
    value: String,
    label: TextKey,
    onChange: (String) -> Unit,
) {
    KomiTextField(value, onChange, label = stringResource(label), password = true)
}

@Composable
private fun SaveButton(
    label: TextKey,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    KomiButton(onClick, stringResource(label), Modifier.alignSelf(AlignSelf.FlexEnd), ButtonVariant.Tonal, ButtonSize.Sm, enabled)
}

@Composable
private fun TranslationTarget(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    val label = stringResource(Texts.translation_auto_target_label)
    val target = SupportedTranslationLanguages.findByCode(state.autoTranslateTargetLang)?.displayName ?: stringResource(Texts.language_follow_system)
    KomiText(label, Modifier.margin(bottom = 6.px), TextRole.Caption, Palette.OnSurfaceVariant.value())
    PlainButton(
        { onAction(TweaksAction.OnTranslationTargetPickerOpen) },
        CornerStyle
            .toModifier()
            .then(RippleStyle.toModifier())
            .ariaLabel("$label: $target")
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .justifyContent(JustifyContent.SpaceBetween)
            .gap(8.px)
            .width(100.percent)
            .padding(topBottom = 12.px, leftRight = 14.px)
            .backgroundColor(Palette.Surface.value()),
    ) {
        KomiText(target, role = TextRole.Label, maxLines = 1, ellipsis = true, tag = "span")
        KomiIcon(Icons.Filled.ExpandMore, Modifier.color(Palette.OnSurfaceVariant.value()), 20.px)
    }
    if (state.translationTargetPickerOpen) {
        SettingsLanguageSheet(
            label,
            state.translationLanguageOptions,
            state.autoTranslateTargetLang,
            state.languageQuery,
            onQuery = { onAction(TweaksAction.OnLanguageQueryChange(it)) },
            onSelect = { onAction(TweaksAction.OnAutoTranslateTargetSelected(it)) },
            onDismiss = { onAction(TweaksAction.OnTranslationTargetPickerDismiss) },
        )
    }
}
