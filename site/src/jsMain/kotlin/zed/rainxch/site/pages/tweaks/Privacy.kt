package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiDrillRow
import zed.rainxch.site.components.KomiListContainer
import zed.rainxch.site.components.KomiListRow
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiSwitch
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.SheetPlacement
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.resources.stringResource
import zed.rainxch.tweaks.presentation.TweaksAction
import zed.rainxch.tweaks.presentation.TweaksState
import zed.rainxch.tweaks.presentation.components.desktop.DesktopSection

/** `privacySection`, without the downloaded files nor the clipboard, which a page only reads when it is clicked. */
@Composable
fun PrivacySection(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    SettingsSectionHead(DesktopSection.PRIVACY)
    KomiListContainer {
        val hideSeen = stringResource(Texts.tweaks_privacy_hide_seen_title)
        KomiListRow(hideSeen, stringResource(Texts.tweaks_privacy_hide_seen_body)) {
            KomiSwitch(state.isHideSeenEnabled, { onAction(TweaksAction.OnHideSeenToggled(it)) }, hideSeen)
        }
        KomiListRow(stringResource(Texts.tweaks_privacy_clear_viewed_title), stringResource(Texts.tweaks_privacy_clear_viewed_body)) {
            KomiButton(
                { onAction(TweaksAction.OnClearSeenHistoryRequest) },
                stringResource(Texts.tweaks_privacy_clear_viewed_dialog_confirm),
                variant = ButtonVariant.Destructive,
                size = ButtonSize.Sm,
            )
        }
        KomiDrillRow(stringResource(Texts.tweaks_privacy_hidden_repos_title), stringResource(Texts.tweaks_privacy_hidden_repos_body), href = SiteRoutes.HIDDEN)
    }
    KomiListContainer {
        KomiDrillRow(stringResource(Texts.tweaks_entry_access_tokens), stringResource(Texts.tweaks_entry_subtitle_tap), href = SiteRoutes.HOST_TOKENS)
    }
    if (state.isClearSeenHistoryDialogVisible) {
        KomiSheet(
            { onAction(TweaksAction.OnClearSeenHistoryDismiss) },
            SheetPlacement.Center,
            stringResource(Texts.tweaks_privacy_clear_viewed_dialog_title),
            footer = { close ->
                Div(Modifier.display(DisplayStyle.Flex).gap(8.px).toAttrs()) {
                    KomiButton(close, stringResource(Texts.cancel), variant = ButtonVariant.Text)
                    KomiButton(
                        { onAction(TweaksAction.OnClearSeenHistoryConfirm) },
                        stringResource(Texts.tweaks_privacy_clear_viewed_dialog_confirm),
                        variant = ButtonVariant.Destructive,
                    )
                }
            },
        ) { KomiText(stringResource(Texts.tweaks_privacy_clear_viewed_dialog_body), tag = "p") }
    }
}
