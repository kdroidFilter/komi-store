package zed.rainxch.site

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.navigation.remove
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.model.error.RateLimitInfo
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.githubstore.MainAction
import zed.rainxch.githubstore.MainState
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiDialog
import zed.rainxch.site.components.KomiLinkButton
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

/** What the whole app says over any page: the quota of GitHub's API, a session that ended. */
@Composable
fun AppDialogs(
    state: MainState,
    onAction: (MainAction) -> Unit,
) {
    if (BasePath.remove(window.location.pathname) == SiteRoutes.SIGN_IN) return
    state.rateLimitInfo?.takeIf { state.showRateLimitDialog }?.let { info ->
        RateLimitDialog(info, state.isLoggedIn) { onAction(MainAction.DismissRateLimitDialog) }
    }
    if (state.showSessionExpiredDialog) {
        SessionExpiredDialog { onAction(MainAction.DismissSessionExpiredDialog) }
    }
}

@Composable
private fun RateLimitDialog(
    info: RateLimitInfo,
    signedIn: Boolean,
    onDismiss: () -> Unit,
) {
    val minutes = remember(info) { info.timeUntilReset().inWholeMinutes.toInt() }
    KomiDialog(
        onDismiss,
        stringResource(Texts.rate_limit_exceeded),
        Icons.Filled.Warning,
        Palette.Error.value(),
        buttons = { close ->
            KomiButton(close, stringResource(Texts.rate_limit_close), variant = ButtonVariant.Text, size = ButtonSize.Sm)
            if (signedIn) {
                KomiButton(close, stringResource(Texts.rate_limit_ok), size = ButtonSize.Sm)
            } else {
                KomiLinkButton(SiteRoutes.SIGN_IN, stringResource(Texts.rate_limit_sign_in), size = ButtonSize.Sm)
            }
        },
    ) {
        val used = if (signedIn) stringResource(Texts.rate_limit_used_all, info.limit) else stringResource(Texts.rate_limit_used_all_free, 60)
        KomiText(used, color = Palette.Outline.value(), tag = "p")
        KomiText(stringResource(Texts.rate_limit_resets_in_minutes, minutes), role = TextRole.Label, tag = "p")
        if (!signedIn) KomiText(stringResource(Texts.rate_limit_tip_sign_in), color = Palette.Primary.value(), tag = "p")
    }
}

@Composable
private fun SessionExpiredDialog(onDismiss: () -> Unit) {
    KomiDialog(
        onDismiss,
        stringResource(Texts.session_expired_title),
        Icons.Filled.LockOpen,
        Palette.Error.value(),
        buttons = { close ->
            KomiButton(close, stringResource(Texts.continue_as_guest), variant = ButtonVariant.Text, size = ButtonSize.Sm)
            KomiLinkButton(SiteRoutes.SIGN_IN, stringResource(Texts.sign_in_again), size = ButtonSize.Sm)
        },
    ) {
        KomiText(stringResource(Texts.session_expired_message), color = Palette.Outline.value(), tag = "p")
        KomiText(stringResource(Texts.session_expired_hint), color = Palette.Primary.value(), tag = "p")
    }
}
