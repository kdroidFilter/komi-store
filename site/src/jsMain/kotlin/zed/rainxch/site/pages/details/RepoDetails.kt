package zed.rainxch.site.pages.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.functions.clamp
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.js.Date
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.browser.window
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.model.account.github.GithubRepoSummary
import zed.rainxch.core.domain.model.error.RefreshError
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.details.presentation.DetailsAction
import zed.rainxch.details.presentation.DetailsEvent
import zed.rainxch.details.presentation.DetailsState
import zed.rainxch.details.presentation.DetailsViewModel
import zed.rainxch.details.presentation.model.DetailsErrorKind
import zed.rainxch.site.components.AnimateItems
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.CornerStyle
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.Dropdown
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LoadingIndicator
import zed.rainxch.site.components.LocalInBar
import zed.rainxch.site.components.MenuItem
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.ShownRepo
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.VisitedPages
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.SiteTexts
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.SeededTheme
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.faded

/** `-1`: the repository is known by its owner and its name. */
internal const val NO_ID = -1L

/** `contentWidthCap`: the share of the window the texts take, from the visitor's settings. */
val ContentWidthShare by StyleVariable<CSSLengthNumericValue>(55.vw)

val DetailsColumnStyle =
    CssStyle.base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(24.px)
            .padding(16.px)
            .margin(leftRight = autoLength)
            .maxWidth(clamp(480.px, ContentWidthShare.value(), 1600.px))
    }

/** A repository, beside its list ([onClose]) or on its own page: `DetailsRoot`. */
@Composable
fun RepoDetails(
    repo: ShownRepo,
    onClose: (() -> Unit)? = null,
) {
    val viewModel = siteViewModel<DetailsViewModel>(LocalPageEntry.current, NO_ID, repo.owner, repo.name, false, repo.host, null)
    val state by viewModel.state.collectAsState()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is DetailsEvent.OnMessage -> Toasts.show(event.message)
            is DetailsEvent.OnRefreshError -> Toasts.show(SiteTexts.text(event.kind.message, event.retryAfterSeconds ?: 0))
            // The companion apps of an installation, which a page doesn't do
            is DetailsEvent.OnOpenRepositoryInApp -> Unit
        }
    }

    SeededTheme(state.userProfile?.avatarUrl ?: state.repository?.owner?.avatarUrl) {
        Screen(
            title = "${repo.owner}/${repo.name} | Komi Store",
            topBar = {
                KomiTopBar(
                    title = "",
                    backTo = SiteRoutes.EXPLORE,
                    onBack = onClose,
                    actions = state.repository?.let { { DetailsActions(state, it, viewModel::onAction) } },
                )
            },
        ) {
            val error = state.errorMessage
            when {
                state.isLoading -> Div(CenteredStyle.toModifier().minHeight(70.vh).toAttrs()) { LoadingIndicator() }
                error != null -> DetailsError(error, onClose) { viewModel.onAction(DetailsAction.Retry) }
                else -> DetailsContent(state, repo, viewModel::onAction)
            }
        }
        state.handoff?.let { PlatformHandoffSheet(it, viewModel::onAction) }
    }
}

@Composable
private fun DetailsContent(
    state: DetailsState,
    shown: ShownRepo,
    onAction: (DetailsAction) -> Unit,
) {
    val repository = state.repository ?: return
    val onGitHub = repository.sourceHost == null
    Div(DetailsColumnStyle.toModifier().toAttrs()) {
        AnimateItems()
        DetailsHeader(state, repository, onAction)
        ReleaseSection(state, onAction)
        state.stats?.let { stats ->
            StatsSection(
                stats,
                issuesHref = SiteRoutes.repo(shown.owner, shown.name, section = "issues").takeIf { onGitHub },
                securityHref = SiteRoutes.repo(shown.owner, shown.name, section = "security").takeIf { onGitHub },
            )
        }
        state.selectedRelease?.let { WhatsNewSection(it, SiteRoutes.repo(shown.owner, shown.name, shown.host, "whats-new")) }
        state.readmeMarkdown?.let { AboutSection(it, state.readmeLanguage, SiteRoutes.repo(shown.owner, shown.name, shown.host, "about")) }
    }
}

private val RefreshError.message: TextKey
    get() =
        when (this) {
            RefreshError.COOLDOWN -> Texts.details_refresh_snackbar_cooldown
            RefreshError.BUDGET_EXHAUSTED -> Texts.details_refresh_snackbar_budget_exhausted
            RefreshError.ARCHIVED -> Texts.details_refresh_snackbar_archived
            RefreshError.NOT_FOUND -> Texts.details_refresh_snackbar_not_found
            RefreshError.UPSTREAM -> Texts.details_refresh_snackbar_upstream
            RefreshError.GENERIC -> Texts.details_refresh_snackbar_generic
        }

/** The top bar: the repository's own page, and the rest under "more". */
@Composable
private fun DetailsActions(
    state: DetailsState,
    repository: GithubRepoSummary,
    onAction: (DetailsAction) -> Unit,
) {
    val cooldown = rememberSecondsUntil(state.refreshCooldownUntilEpochMs)
    val inBar = LocalInBar.current
    KomiIconButton(Icons.Rounded.OpenInBrowser, stringResource(Texts.open_repository), {}, href = repository.htmlUrl)
    if (!inBar) Div(Modifier.size(2.px, 28.px).margin(leftRight = 3.px).backgroundColor(Palette.Divider.value()).toAttrs())
    Dropdown(
        listOf(
            MenuItem(
                stringResource(if (state.isStarred) Texts.repository_starred else Texts.repository_not_starred),
                if (state.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            ) { onAction(DetailsAction.OnToggleStar) },
            MenuItem(
                stringResource(if (state.isFavourite) Texts.remove_from_favourites else Texts.add_to_favourites),
                if (state.isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            ) { onAction(DetailsAction.OnToggleFavorite) },
            MenuItem(stringResource(Texts.share_repository), Icons.Rounded.Share) { onAction(DetailsAction.OnShareClick) },
            MenuItem(
                if (cooldown > 0) stringResource(Texts.details_refresh_cooldown, cooldown) else stringResource(Texts.details_refresh),
                Icons.Rounded.Refresh,
                enabled = cooldown == 0 && !state.isRefreshing,
            ) { onAction(DetailsAction.Refresh) },
        ),
    ) { open -> KomiIconButton(if (inBar) Icons.Rounded.MoreVert else Icons.Filled.MoreHoriz, stringResource(Texts.cd_more_actions), open) }
}

@Composable
private fun rememberSecondsUntil(epochMillis: Long?): Int {
    fun left() = epochMillis?.let { ((it - Date.now() + 999) / 1000).toInt().coerceAtLeast(0) } ?: 0
    var seconds by remember(epochMillis) { mutableStateOf(left()) }
    LaunchedEffect(epochMillis) {
        while (seconds > 0) {
            delay(500.milliseconds)
            seconds = left()
        }
    }
    return seconds
}

@Composable
private fun DetailsError(
    message: String,
    onClose: (() -> Unit)?,
    onRetry: () -> Unit,
) {
    val kind = remember(message) { DetailsErrorKind.of(message) }
    val tint = if (kind == DetailsErrorKind.GENERIC) Palette.Error.value() else Palette.Primary.value()
    val router = rememberPageContext().router
    Div(CenteredStyle.toModifier().minHeight(80.vh).padding(24.px).toAttrs()) {
        Div(
            surface()
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .alignItems(AlignItems.Center)
                .gap(16.px)
                .width(100.percent)
                .maxWidth(480.px)
                .innerPadding(32, 24)
                .toAttrs(),
        ) {
            Div(
                CenteredStyle.toModifier().then(CornerSmallStyle.toModifier()).size(72.px).backgroundColor(tint.faded(15)).color(tint).toAttrs(),
            ) { KomiIcon(kind.icon, size = 36.px) }
            KomiText(stringResource(kind.title), role = TextRole.CardTitle, textAlign = TextAlign.Center, tag = "h1")
            KomiText(stringResource(kind.subtitle), color = Palette.OnSurfaceVariant.value(), textAlign = TextAlign.Center, tag = "p")
            if (kind == DetailsErrorKind.RATE_LIMIT) {
                KomiText(
                    message,
                    CornerStyle.toModifier().width(100.percent).padding(topBottom = 8.px, leftRight = 12.px).backgroundColor(Palette.SurfaceContainerHigh.value()),
                    color = Palette.OnSurfaceVariant.value(),
                    textAlign = TextAlign.Center,
                )
            }
            Div(Modifier.display(DisplayStyle.Flex).gap(8.px).width(100.percent).margin(top = 8.px).toAttrs()) {
                val goBack = onClose ?: { if (VisitedPages.canGoBack) window.history.back() else router.navigateTo(SiteRoutes.EXPLORE) }
                KomiButton(goBack, stringResource(Texts.error_state_go_back), Modifier.flex(1, 1, 0.px), ButtonVariant.Text)
                KomiButton(onRetry, stringResource(Texts.retry), Modifier.flex(1, 1, 0.px))
            }
        }
    }
}

private val DetailsErrorKind.icon: IconData
    get() =
        when (this) {
            DetailsErrorKind.OFFLINE -> Icons.Outlined.CloudOff
            DetailsErrorKind.RATE_LIMIT -> Icons.Outlined.HourglassEmpty
            DetailsErrorKind.NOT_FOUND -> Icons.Outlined.SearchOff
            DetailsErrorKind.GENERIC -> Icons.Outlined.SentimentDissatisfied
        }
