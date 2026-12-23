package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.SavedStateHandle
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.functions.clamp
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.autoFocus
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.auth.presentation.AuthenticationAction
import zed.rainxch.auth.presentation.AuthenticationEvents
import zed.rainxch.auth.presentation.AuthenticationState
import zed.rainxch.auth.presentation.AuthenticationViewModel
import zed.rainxch.auth.presentation.mapper.messageRes
import zed.rainxch.auth.presentation.model.AuthLoginState
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.CornerStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiLinkButton
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SheetPlacement
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.pages.details.ContentWidthShare
import zed.rainxch.site.resources.AppIcons
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize

/** The key of the sign-in under way, which only the app's browser hand-off needs. */
private val SignInHandle = SavedStateHandle()

/**
 * `AuthenticationRoot` in the app, with the one way a page has: a personal access token. GitHub doesn't answer the
 * device codes of another site, and the hand-off of the browser sign-in comes back to the app.
 */
@Page
@Composable
fun SignInPage() {
    val viewModel = siteViewModel<AuthenticationViewModel>(LocalPageEntry.current, SignInHandle)
    val state by viewModel.state.collectAsState()
    val router = rememberPageContext().router

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            AuthenticationEvents.OnNavigateToMain -> router.navigateTo(SiteRoutes.EXPLORE)
        }
    }

    Screen("${stringResource(Texts.pat_sheet_title)} | Komi Store", topBar = {}) {
        Div(SignInStyle.toModifier().toAttrs()) {
            Img(BasePath.prependTo("/app-icon.webp"), alt = "", attrs = CornerStyle.toModifier().size(96.px).flexShrink(0).margin(bottom = 24.px).toAttrs())
            if (state.loginState is AuthLoginState.LoggedIn) SignedIn() else SignedOut { viewModel.onAction(AuthenticationAction.OpenPatSheet) }
        }
    }
    if (state.isPatSheetVisible) TokenSheet(state, viewModel::onAction)
}

val SignInStyle =
    CssStyle.base {
        Modifier
            .position(Position.Relative)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .minHeight(100.vh)
            .maxWidth(clamp(480.px, ContentWidthShare.value(), 1600.px))
            .margin(leftRight = autoLength)
            .padding(top = 56.px, leftRight = 24.px, bottom = 16.px)
    }

@Composable
private fun SignedOut(onSignIn: () -> Unit) {
    KomiText(stringResource(Texts.unlock_full_experience), Modifier.margin(bottom = 20.px), TextRole.Display, textAlign = TextAlign.Center, tag = "h1")
    Div(
        surface()
            .innerPadding(18, 18)
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(14.px)
            .width(100.percent)
            .margin(bottom = 24.px)
            .toAttrs(),
    ) {
        Div(
            CornerStyle
                .toModifier()
                .size(40.px)
                .flexShrink(0)
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .backgroundColor(Palette.PrimaryTint.value())
                .color(Palette.Primary.value())
                .toAttrs(),
        ) { KomiIcon(AppIcons.Github, size = 22.px) }
        Div {
            KomiText(stringResource(Texts.more_requests), role = TextRole.CardTitle, tag = "h2")
            KomiText(stringResource(Texts.more_requests_description), Modifier.margin(top = 2.px), color = Palette.OnSurfaceVariant.value(), tag = "p")
        }
    }
    KomiButton(
        onSignIn,
        stringResource(Texts.pat_submit),
        Modifier.height(52.px).margin(top = autoLength, bottom = 10.px),
        size = ButtonSize.Lg,
        fullWidth = true,
        leadingIcon = AppIcons.Github,
    )
    KomiLinkButton(SiteRoutes.EXPLORE, stringResource(Texts.continue_as_guest), variant = ButtonVariant.Text, size = ButtonSize.Sm)
}

@Composable
private fun SignedIn() {
    Div(CenteredStyle.toModifier().flex(1, 1, autoLength).toAttrs()) {
        Div(
            CornerSmallStyle
                .toModifier()
                .size(80.px)
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .backgroundColor(Palette.PrimaryTint.value())
                .color(Palette.Primary.value())
                .toAttrs(),
        ) { KomiIcon(Icons.Filled.CheckCircle, size = 40.px) }
        KomiText(stringResource(Texts.signed_in), Modifier.margin(top = 18.px), TextRole.CardTitle, tag = "h1")
        KomiText(stringResource(Texts.redirecting_message), Modifier.margin(top = 6.px), color = Palette.OnSurfaceVariant.value())
    }
}

@Composable
private fun TokenSheet(
    state: AuthenticationState,
    onAction: (AuthenticationAction) -> Unit,
) {
    KomiSheet({ onAction(AuthenticationAction.DismissPatSheet) }, SheetPlacement.Bottom) { close ->
        Div(
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(14.px)
                .padding(leftRight = 24.px, bottom = 24.px)
                .toAttrs(),
        ) {
            KomiText(stringResource(Texts.pat_sheet_title), role = TextRole.CardTitle, tag = "h2")
            KomiText(stringResource(Texts.pat_sheet_description), color = Palette.OnSurfaceVariant.value(), tag = "p")
            KomiLinkButton(
                AuthenticationViewModel.PAT_SETTINGS_URL,
                stringResource(Texts.pat_open_settings),
                TokenSheetButton,
                ButtonVariant.Outline,
                external = true,
                fullWidth = true,
            )
            KomiTextField(
                state.patInput,
                { onAction(AuthenticationAction.OnPatInputChanged(it)) },
                label = stringResource(Texts.pat_input_label),
                placeholder = stringResource(Texts.pat_input_placeholder),
                error = state.patError?.let { stringResource(it.messageRes()) },
                password = true,
                enabled = !state.isPatSubmitting,
                autoFocus = WindowSize.isDesktop(),
                onCommit = { onAction(AuthenticationAction.SubmitPat) },
            )
            Div(Modifier.display(DisplayStyle.Flex).gap(10.px).toAttrs()) {
                KomiButton(close, stringResource(Texts.pat_cancel), TokenSheetButton.flex(1, 1, 0.px), ButtonVariant.Outline, enabled = !state.isPatSubmitting)
                KomiButton(
                    { onAction(AuthenticationAction.SubmitPat) },
                    stringResource(Texts.pat_submit),
                    TokenSheetButton.flex(1, 1, 0.px),
                    enabled = state.patInput.isNotBlank(),
                    loading = state.isPatSubmitting,
                )
            }
        }
    }
}

private val TokenSheetButton = Modifier.height(48.px).margin(0.px)
