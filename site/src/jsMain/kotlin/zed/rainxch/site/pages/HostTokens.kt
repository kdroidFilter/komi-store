package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.model.account.ForgeKind
import zed.rainxch.core.domain.model.account.HostToken
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.texts.getString
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.Dropdown
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiDialog
import zed.rainxch.site.components.KomiFab
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiLinkButton
import zed.rainxch.site.components.KomiListContainer
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LoadingIndicator
import zed.rainxch.site.components.MenuItem
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.ToastTone
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.manga
import zed.rainxch.tweaks.presentation.hosttokens.DraftMode
import zed.rainxch.tweaks.presentation.hosttokens.HostTokensAction
import zed.rainxch.tweaks.presentation.hosttokens.HostTokensEvent
import zed.rainxch.tweaks.presentation.hosttokens.HostTokensState
import zed.rainxch.tweaks.presentation.hosttokens.HostTokensViewModel
import zed.rainxch.tweaks.presentation.hosttokens.ValidationLine

/** `HostTokensRoot` in the app. */
@Page
@Composable
fun HostTokensPage() {
    val viewModel = siteViewModel<HostTokensViewModel>()
    val state by viewModel.state.collectAsState()
    val onAction = viewModel::onAction

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is HostTokensEvent.Message -> Toasts.show(event.text)

            // The pages of the forges are links here
            is HostTokensEvent.OpenUrl -> Unit

            is HostTokensEvent.TokenDeletedWithUndo ->
                Toasts.show(
                    getString(Texts.host_tokens_undo_snackbar, event.deleted.host),
                    ToastTone.Warning,
                    getString(Texts.host_tokens_undo_action) to { onAction(HostTokensAction.OnUndoDelete) },
                )
        }
    }

    val hasTokens = state.tokens.isNotEmpty()
    val add = @Composable { KomiFab(Icons.Filled.Add, stringResource(Texts.host_tokens_action_add), { onAction(HostTokensAction.OnAddClicked) }) }
    val title = stringResource(Texts.host_tokens_title)
    Screen("$title | Komi Store", { KomiTopBar(title, backTo = SiteRoutes.TWEAKS) }, screentone = true) {
        Div(Modifier.position(Position.Relative).padding(leftRight = 16.px, bottom = 88.px).toAttrs()) {
            if (state.isOAuthSignedInToGithub) CoexistenceNote()
            when {
                state.isLoading -> Div(CenteredStyle.toModifier().toAttrs()) { LoadingIndicator() }

                hasTokens ->
                    KomiListContainer {
                        state.tokens.forEach { token -> key(token.host) { TokenRow(token, state, onAction) } }
                    }

                else -> {
                    KomiText(stringResource(Texts.host_tokens_empty_title), Modifier.padding(top = 8.px), TextRole.SectionTitle, tag = "h2")
                    KomiText(stringResource(Texts.host_tokens_empty_subtitle), Modifier.margin(top = 4.px), color = Palette.OnSurfaceVariant.value(), tag = "p")
                    KomiText(
                        stringResource(Texts.host_tokens_picker_title),
                        Modifier.margin(top = 16.px, bottom = 12.px),
                        TextRole.Overline,
                        Palette.OnSurfaceVariant.value(),
                        tag = "h3",
                    )
                    Forges(state.visiblePresetForges, onAction)
                }
            }
        }
        if (hasTokens) add()
    }

    when (val mode = state.draftMode) {
        DraftMode.Closed -> Unit

        DraftMode.Picker ->
            KomiDialog(
                { onAction(HostTokensAction.OnAddDismiss) },
                stringResource(Texts.host_tokens_picker_title),
                buttons = { close -> KomiButton(close, stringResource(Texts.host_tokens_action_cancel), variant = ButtonVariant.Text, size = ButtonSize.Sm) },
            ) { Forges(state.visiblePresetForges, onAction) }

        is DraftMode.Compose -> TokenDialog(state, mode.replacingExisting, onAction)
    }
}

@Composable
private fun CoexistenceNote() {
    Div(
        surface()
            .innerPadding(12, 14)
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(12.px)
            .margin(bottom = 12.px)
            .color(Palette.OnSurfaceVariant.value())
            .toAttrs(),
    ) {
        KomiIcon(Icons.Filled.Info, size = 18.px)
        KomiText(stringResource(Texts.host_tokens_oauth_coexistence), tag = "p")
    }
}

/** A forge to add a token for. Its line is thinner than the one of the settings. */
val ForgeRowStyle =
    CssStyle {
        base { Modifier.padding(topBottom = 12.px, leftRight = 16.px) }
        cssRule(":not(:last-child)") { Modifier.boxShadow(0.px, (-2).px, 0.px, 0.px, Palette.Divider.value(), inset = true) }
        manga { Modifier.padding(leftRight = 13.px, topBottom = 12.px) }
        manga(":first-child") { Modifier.padding { top(9.px) } }
    }

val OtherForgeStyle =
    CssStyle {
        base { Modifier.width(100.percent).padding(16.px) }
        manga { Modifier.padding(top = 16.px, leftRight = 13.px, bottom = 13.px) }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
private fun Forges(
    forges: List<ForgeKind>,
    onAction: (HostTokensAction) -> Unit,
) {
    KomiListContainer {
        forges.forEach { forge ->
            Li(ForgeRowStyle.toModifier().toAttrs()) {
                ForgeName(forge.displayName, forge.tokenHost, Palette.Primary.value())
                Div(Modifier.display(DisplayStyle.Flex).justifyContent(JustifyContent.FlexEnd).gap(8.px).margin(top = 4.px).toAttrs()) {
                    KomiLinkButton(
                        forge.tokenCreationUrl,
                        stringResource(Texts.host_tokens_picker_open_page),
                        variant = ButtonVariant.Text,
                        size = ButtonSize.Sm,
                        external = true,
                        leadingIcon = Icons.Filled.OpenInBrowser,
                    )
                    KomiButton(
                        { onAction(HostTokensAction.OnPickPresetForge(forge)) },
                        stringResource(Texts.host_tokens_picker_paste),
                        variant = ButtonVariant.Text,
                        size = ButtonSize.Sm,
                    )
                }
            }
        }
        Li {
            PlainButton({ onAction(HostTokensAction.OnPickOtherForge) }, OtherForgeStyle.toModifier().then(RippleStyle.toModifier())) {
                ForgeName(stringResource(Texts.host_tokens_picker_other), stringResource(Texts.host_tokens_picker_other_subtitle), Palette.OnSurfaceVariant.value())
            }
        }
    }
}

@Composable
private fun ForgeName(
    name: String,
    detail: String,
    color: CSSColorValue,
) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).toAttrs()) {
        KomiIcon(Icons.Filled.VpnKey, Modifier.color(color))
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            KomiText(name, role = TextRole.CardTitle)
            KomiText(detail, color = Palette.OnSurfaceVariant.value())
        }
    }
}

@Composable
private fun TokenDialog(
    state: HostTokensState,
    replaced: HostToken?,
    onAction: (HostTokensAction) -> Unit,
) {
    KomiDialog(
        { onAction(HostTokensAction.OnAddDismiss) },
        replaced?.let { stringResource(Texts.host_tokens_compose_replace_title, it.host) } ?: stringResource(Texts.host_tokens_compose_add_title),
        buttons = { close ->
            KomiButton(close, stringResource(Texts.host_tokens_action_cancel), variant = ButtonVariant.Text, size = ButtonSize.Sm)
            KomiButton({ onAction(HostTokensAction.OnAddConfirm) }, stringResource(Texts.host_tokens_action_save), variant = ButtonVariant.Text, size = ButtonSize.Sm)
        },
    ) {
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(8.px).toAttrs()) {
            val save = { onAction(HostTokensAction.OnAddConfirm) }
            if (state.draftForge == null) {
                val normalized = state.draftHostNormalized.takeIf { it.isNotBlank() && it != state.draftHost.trim() }
                KomiTextField(
                    state.draftHost,
                    { onAction(HostTokensAction.OnDraftHostChanged(it)) },
                    label = stringResource(Texts.host_tokens_compose_field_forge_address),
                    error = state.draftHostError?.let { stringResource(it) },
                    helper = normalized?.let { stringResource(Texts.host_tokens_compose_will_connect, it) },
                    onCommit = save,
                )
            }
            KomiTextField(
                state.draftToken,
                { onAction(HostTokensAction.OnDraftTokenChanged(it)) },
                label = stringResource(Texts.host_tokens_field_token),
                error = state.draftTokenError?.let { stringResource(it) },
                helper =
                    state.draftDetectedTokenKind?.let { stringResource(Texts.host_tokens_compose_detected, it) }
                        ?: replaced?.let { stringResource(Texts.host_tokens_compose_replace_hint) },
                password = true,
                onCommit = save,
            )
            KomiTextField(
                state.draftDisplayName,
                { onAction(HostTokensAction.OnDraftDisplayNameChanged(it)) },
                label = stringResource(Texts.host_tokens_field_display_name),
                onCommit = save,
            )
        }
    }
}

val TokenRowStyle =
    CssStyle {
        base {
            Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(4.px).padding(top = 12.px, right = 8.px, bottom = 12.px, left = 16.px)
        }
        cssRule(":not(:last-child)") { Modifier.boxShadow(0.px, (-2).px, 0.px, 0.px, Palette.Divider.value(), inset = true) }
        manga { Modifier.padding(top = 12.px, right = 5.px, bottom = 12.px, left = 13.px) }
        manga(":first-child") { Modifier.padding { top(9.px) } }
        manga(":last-child") { Modifier.padding { bottom(9.px) } }
    }

@Composable
private fun TokenRow(
    token: HostToken,
    state: HostTokensState,
    onAction: (HostTokensAction) -> Unit,
) {
    val forge = ForgeKind.fromHost(token.host)
    val validation = state.validationByHost[token.host]
    Li(TokenRowStyle.toModifier().toAttrs()) {
        KomiIcon(Icons.Filled.VpnKey, Modifier.color(Palette.Primary.value()).margin(right = 8.px))
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            KomiText(forge?.displayName ?: token.host, role = TextRole.CardTitle, tag = "h2")
            val wrong = validation?.isSuccess == false
            KomiText(tokenDetail(token, validation), color = (if (wrong) Palette.Error else Palette.OnSurfaceVariant).value())
        }
        if (token.host in state.validatingHosts) {
            CircularProgress(20.px)
        } else {
            KomiIconButton(
                Icons.Filled.Check,
                stringResource(Texts.host_tokens_row_validate),
                { onAction(HostTokensAction.OnValidate(token.host)) },
                variant = ButtonVariant.Text,
            )
        }
        val entries =
            listOfNotNull(
                MenuItem(stringResource(Texts.host_tokens_row_edit_label)) { onAction(HostTokensAction.OnEditLabel(token)) },
                MenuItem(stringResource(Texts.host_tokens_row_replace_token)) { onAction(HostTokensAction.OnReplaceToken(token)) },
                forge?.let {
                    MenuItem(stringResource(Texts.host_tokens_row_open_token_page, it.displayName)) { window.open(it.tokenCreationUrl, "_blank", "noopener") }
                },
                MenuItem(stringResource(Texts.host_tokens_action_delete)) { onAction(HostTokensAction.OnDelete(token.host)) },
            )
        Dropdown(entries) { open -> KomiIconButton(Icons.Filled.MoreVert, stringResource(Texts.host_tokens_row_menu), open, variant = ButtonVariant.Text) }
    }
}

/** What is known of a token: whether its forge took it, or the name it was given. */
@Composable
private fun tokenDetail(
    token: HostToken,
    validation: ValidationLine?,
): String =
    when {
        validation == null -> token.displayName ?: token.host

        validation.isSuccess -> {
            val valid = stringResource(Texts.host_tokens_row_valid_short, validation.login ?: token.displayName ?: token.host)
            validation.rateLimitRemaining?.let { "$valid · ${stringResource(Texts.host_tokens_row_valid_rate, it)}" } ?: valid
        }

        else -> stringResource(Texts.host_tokens_row_invalid_short, validation.errorMessage.orEmpty())
    }
