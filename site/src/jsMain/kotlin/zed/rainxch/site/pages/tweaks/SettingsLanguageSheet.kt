package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ul
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.ariaPressed
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.pressable
import zed.rainxch.site.components.surface
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.tweaks.presentation.model.LanguagePickerOption
import zed.rainxch.tweaks.presentation.model.matching

/** `LanguagePickerSheet`: the languages of the app, or the ones of the translations. */
@Composable
fun SettingsLanguageSheet(
    title: String,
    options: List<LanguagePickerOption>,
    selected: String?,
    query: String,
    onQuery: (String) -> Unit,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
    intro: String? = null,
) {
    KomiSheet(onDismiss, title = title) {
        intro?.let { KomiText(it, Modifier.margin(top = 4.px, leftRight = 4.px, bottom = 12.px), color = Palette.OnSurfaceVariant.value(), tag = "p") }
        KomiTextField(
            query,
            onQuery,
            Modifier.role("search"),
            placeholder = stringResource(Texts.tweaks_search_placeholder),
            leadingIcon = Icons.Rounded.Search,
            onClear = { onQuery("") },
            type = InputType.Search,
        )
        Ul(
            Modifier
                .listStyle(ListStyleType.None)
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(8.px)
                .padding(topBottom = 12.px, leftRight = 0.px)
                .toAttrs(),
        ) {
            if (query.isBlank()) {
                LanguageRow(stringResource(Texts.language_follow_system), null, selected == null) { onSelect(null) }
            }
            options.matching(query).forEach { option ->
                key(option.id) { LanguageRow(option.title, option.tag, option.id == selected) { onSelect(option.id) } }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    title: String,
    tag: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Li {
        PlainButton(
            onClick,
            surface()
                .then(pressable())
                .innerPadding(14, 16)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(12.px)
                .width(100.percent)
                .ariaPressed(selected),
        ) {
            if (tag == null) {
                Div(
                    CornerSmallStyle
                        .toModifier()
                        .size(40.px)
                        .display(DisplayStyle.Grid)
                        .placeItems(AlignItems.Center, JustifyItems.Center)
                        .backgroundColor(Palette.SurfaceContainerHigh.value())
                        .color(Palette.OnSurfaceVariant.value())
                        .toAttrs(),
                ) { KomiIcon(Icons.Outlined.PhoneAndroid, size = 22.px) }
            }
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                KomiText(title, role = TextRole.ItemTitle, maxLines = 1, ellipsis = true)
                tag?.let { KomiText(it, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1) }
            }
            if (selected) KomiIcon(Icons.Filled.Check, Modifier.color(Palette.Primary.value()))
        }
    }
}
