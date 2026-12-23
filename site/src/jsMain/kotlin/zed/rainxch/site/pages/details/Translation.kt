package zed.rainxch.site.pages.details

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.details.domain.model.SupportedLanguage
import zed.rainxch.details.presentation.model.SupportedLanguages
import zed.rainxch.details.presentation.model.TranslatableText
import zed.rainxch.details.presentation.model.TranslationState
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CornerStyle
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.SheetPlacement
import zed.rainxch.site.components.SurfaceElevation
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

/** `TranslationCard` */
@Composable
internal fun TranslationCard(
    state: TranslationState,
    deviceLanguage: String,
    text: TranslatableText,
) {
    val target = state.targetLanguageCode ?: deviceLanguage
    val targetName = state.targetLanguageDisplayName ?: languageName(target)
    Div(surface(SurfaceElevation.Flat).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).innerPadding(16, 16).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).toAttrs()) {
            Div(
                CornerStyle
                    .toModifier()
                    .display(DisplayStyle.Grid)
                    .placeItems(AlignItems.Center, JustifyItems.Center)
                    .size(34.px)
                    .backgroundColor(Palette.PrimaryTint.value())
                    .color(Palette.Primary.value())
                    .toAttrs(),
            ) { KomiIcon(Icons.Outlined.Translate, size = 18.px) }
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                KomiText(stringResource(Texts.translation_card_title), role = TextRole.CardTitle, tag = "h2")
                KomiText(
                    when {
                        state.isTranslating -> stringResource(Texts.translation_card_subtitle_translating)
                        state.translatedText == null -> stringResource(Texts.translation_card_subtitle_idle)
                        state.isShowingTranslation -> stringResource(Texts.translation_card_subtitle_translated, targetName)
                        else -> stringResource(Texts.translation_card_subtitle_original)
                    },
                    color = Palette.OnSurfaceVariant.value(),
                    maxLines = 1,
                    ellipsis = true,
                )
            }
        }
        KomiText(stringResource(Texts.translation_card_target_label), Modifier.margin(top = 14.px, bottom = 6.px), TextRole.Overline, Palette.OnSurfaceVariant.value())
        PlainButton(
            text::showLanguagePicker,
            CornerStyle
                .toModifier()
                .then(RippleStyle.toModifier())
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .padding(topBottom = 11.px, leftRight = 13.px)
                .border(1.px, LineStyle.Solid, Palette.Divider.value())
                .backgroundColor(Palette.SurfaceContainerHigh.value()),
        ) {
            KomiIcon(Icons.Outlined.Language, Modifier.color(Palette.OnSurfaceVariant.value()), 18.px)
            KomiText(targetName, Modifier.flex(1, 1, 0.px).margin(leftRight = 10.px), TextRole.Label, maxLines = 1, ellipsis = true)
            KomiIcon(Icons.Filled.ExpandMore, Modifier.color(Palette.OnSurfaceVariant.value()), 20.px, stringResource(Texts.translation_card_change_language))
        }
        val button = Modifier.margin(top = 12.px)
        when {
            state.isTranslating -> KomiButton(text::clearTranslation, stringResource(Texts.translation_card_cancel), button, ButtonVariant.Outline, fullWidth = true, leadingIcon = Icons.Filled.Close)

            state.translatedText != null ->
                KomiButton(
                    text::toggleTranslation,
                    stringResource(if (state.isShowingTranslation) Texts.translation_card_show_original else Texts.translation_card_show_translation),
                    button,
                    fullWidth = true,
                )

            else -> KomiButton({ text.translate(target) }, stringResource(Texts.translation_card_translate_to, targetName), button, fullWidth = true, leadingIcon = Icons.Outlined.Translate)
        }
        state.error?.let { error ->
            Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).margin(top = 10.px).toAttrs()) {
                KomiText(error, Modifier.flex(1, 1, 0.px), color = Palette.Error.value())
                KomiButton({ text.translate(target) }, stringResource(Texts.retry), variant = ButtonVariant.Text, size = ButtonSize.Sm)
            }
        }
        val source = state.detectedSourceLanguage
        if (state.translatedText != null && source != null) {
            KomiText(stringResource(Texts.translation_card_detected_source, languageName(source)), Modifier.margin(top = 8.px), color = Palette.OnSurfaceVariant.value())
        }
    }
}

private fun languageName(code: String): String = SupportedLanguages.all.find { it.code == code }?.displayName ?: code

@Composable
internal fun LanguageSheet(
    query: String,
    languages: List<SupportedLanguage>,
    selected: String,
    deviceLanguage: String,
    text: TranslatableText,
) {
    val device = SupportedLanguages.all.find { it.code == deviceLanguage }
    KomiSheet(text::dismissLanguagePicker, SheetPlacement.Bottom) { close ->
        val choose = { language: SupportedLanguage ->
            close()
            text.translate(language.code)
        }
        KomiText(stringResource(Texts.translate_to), Modifier.padding(topBottom = 6.px).margin(bottom = 8.px), TextRole.CardTitle, tag = "h2")
        KomiTextField(
            query,
            text::onLanguageQueryChange,
            Modifier.margin(topBottom = 8.px, leftRight = 16.px),
            placeholder = stringResource(Texts.search_language),
            leadingIcon = Icons.Rounded.Search,
            onClear = { text.onLanguageQueryChange("") },
        )
        if (query.isBlank() && device != null) {
            PlainButton(
                { choose(device) },
                CornerStyle
                    .toModifier()
                    .then(RippleStyle.toModifier())
                    .display(DisplayStyle.Flex)
                    .alignItems(AlignItems.Center)
                    .gap(10.px)
                    .width(100.percent - 32.px)
                    .margin(topBottom = 4.px, leftRight = 16.px)
                    .padding(topBottom = 10.px, leftRight = 12.px)
                    .backgroundColor(Palette.PrimaryTint.value())
                    .color(Palette.Primary.value()),
            ) {
                KomiIcon(Icons.Filled.Smartphone, size = 18.px)
                Div(Modifier.flex(1, 1, 0.px).toAttrs()) {
                    KomiText(device.displayName, role = TextRole.CardTitle)
                    KomiText(stringResource(Texts.select_language), role = TextRole.Caption)
                }
                if (device.code == selected) KomiIcon(Icons.Filled.CheckCircle, size = 20.px)
            }
        }
        Divider(modifier = Modifier.margin(topBottom = 4.px, leftRight = 16.px))
        Div(SheetListStyle.toModifier().toAttrs()) {
            languages.forEach { language ->
                val chosen = language.code == selected
                PlainButton(
                    { choose(language) },
                    RippleStyle
                        .toModifier()
                        .display(DisplayStyle.Flex)
                        .alignItems(AlignItems.Center)
                        .flexShrink(0)
                        .gap(8.px)
                        .padding(topBottom = 12.px, leftRight = 16.px),
                ) {
                    Div(Modifier.flex(1, 1, 0.px).toAttrs()) {
                        KomiText(language.displayName, role = TextRole.ItemTitle, color = if (chosen) Palette.Primary.value() else Palette.OnSurface.value())
                        KomiText(language.code, role = TextRole.Caption, color = Palette.Outline.value())
                    }
                    if (chosen) KomiIcon(Icons.Filled.CheckCircle, Modifier.color(Palette.Primary.value()), 20.px)
                }
            }
        }
    }
}
