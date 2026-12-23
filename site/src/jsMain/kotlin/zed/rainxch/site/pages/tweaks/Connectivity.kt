package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.texts.Plurals
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.ChipKind
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiChip
import zed.rainxch.site.components.KomiDialog
import zed.rainxch.site.components.KomiDrillRow
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiListContainer
import zed.rainxch.site.components.KomiListRow
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.pluralStringResource
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.tweaks.presentation.TweaksAction
import zed.rainxch.tweaks.presentation.TweaksState
import zed.rainxch.tweaks.presentation.components.desktop.DesktopSection

/** `connectivitySection`, without the proxies nor the mirrors: a page goes through its browser. */
@Composable
fun ConnectivitySection(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    val hosts = state.customForgeHosts.sorted()
    SettingsSectionHead(DesktopSection.CONNECTIVITY)
    KomiListContainer {
        KomiDrillRow(
            stringResource(Texts.custom_forges_entry_label),
            if (hosts.isEmpty()) stringResource(Texts.tweaks_sources_add_a_host) else pluralStringResource(Plurals.custom_forges_count, hosts.size, hosts.size),
        ) { onAction(TweaksAction.OnOpenCustomForgesDialog) }
        hosts.forEach { host ->
            KomiListRow(host) {
                KomiIconButton(
                    Icons.Outlined.DeleteOutline,
                    stringResource(Texts.remove_search_history_item),
                    { onAction(TweaksAction.OnRemoveCustomForge(host)) },
                    variant = ButtonVariant.Destructive,
                )
            }
        }
    }
    TranslationSettings(state, onAction)
    if (state.showCustomForgesDialog) CustomForgesDialog(state, onAction)
}

@Composable
private fun CustomForgesDialog(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    KomiDialog(
        { onAction(TweaksAction.OnDismissCustomForgesDialog) },
        stringResource(Texts.custom_forges_dialog_title),
        buttons = { close -> KomiButton(close, stringResource(Texts.done), variant = ButtonVariant.Text, size = ButtonSize.Sm) },
    ) {
        Div {
            KomiText(
                stringResource(Texts.custom_forges_dialog_builtin_note),
                CornerSmallStyle
                    .toModifier()
                    .margin(bottom = 10.px)
                    .padding(topBottom = 8.px, leftRight = 12.px)
                    .backgroundColor(Palette.PrimaryContainer.value()),
                color = Palette.OnPrimaryContainer.value(),
                tag = "p",
            )
            KomiText(stringResource(Texts.custom_forges_dialog_help), color = Palette.OnSurfaceVariant.value(), tag = "p")
            Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).margin(top = 12.px).toAttrs()) {
                KomiTextField(
                    state.customForgeDraft,
                    { onAction(TweaksAction.OnCustomForgeDraftChanged(it)) },
                    Modifier.flex(1, 1, 0.px),
                    placeholder = "forgejo.example.com",
                    error = state.customForgeError,
                    onCommit = { onAction(TweaksAction.OnAddCustomForge) },
                )
                KomiButton({ onAction(TweaksAction.OnAddCustomForge) }, stringResource(Texts.custom_forges_add_button), variant = ButtonVariant.Text, size = ButtonSize.Sm)
            }
            if (state.customForgeHosts.isEmpty()) {
                KomiText(stringResource(Texts.custom_forges_empty), Modifier.margin(top = 16.px), color = Palette.OnSurfaceVariant.value(), tag = "p")
            } else {
                Div(
                    Modifier
                        .display(DisplayStyle.Flex)
                        .flexDirection(FlexDirection.Column)
                        .alignItems(AlignItems.FlexStart)
                        .gap(4.px)
                        .maxHeight(240.px)
                        .margin(top = 12.px)
                        .overflow { y(Overflow.Auto) }
                        .toAttrs(),
                ) {
                    state.customForgeHosts.forEach { host ->
                        KomiChip(host, kind = ChipKind.Input, onRemove = { onAction(TweaksAction.OnRemoveCustomForge(host)) })
                    }
                }
            }
        }
    }
}
