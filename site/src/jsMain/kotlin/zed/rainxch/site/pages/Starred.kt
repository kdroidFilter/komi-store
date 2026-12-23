package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Code
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.texts.Plurals
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CardFact
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.CoverLinkStyle
import zed.rainxch.site.components.FactChips
import zed.rainxch.site.components.FavoriteToggle
import zed.rainxch.site.components.IconButtonStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiLinkButton
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LoadingIndicator
import zed.rainxch.site.components.OverCoverLink
import zed.rainxch.site.components.Picture
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RepoSearch
import zed.rainxch.site.components.SavedRepoGrid
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SiteLink
import zed.rainxch.site.components.SortMenu
import zed.rainxch.site.components.SurfaceElevation
import zed.rainxch.site.components.TonalBadge
import zed.rainxch.site.components.UnderBarHeightStyle
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.pressable
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.formatCount
import zed.rainxch.site.resources.pluralStringResource
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.starred.presentation.StarredReposAction
import zed.rainxch.starred.presentation.StarredReposState
import zed.rainxch.starred.presentation.StarredReposViewModel
import zed.rainxch.starred.presentation.model.StarredRepositoryUi
import zed.rainxch.starred.presentation.model.StarredSortRule

/** `StarredReposRoot` in the app. */
@Page
@Composable
fun StarredPage() {
    val viewModel = siteViewModel<StarredReposViewModel>()
    val state by viewModel.state.collectAsState()
    val hasRepos = state.starredRepositories.isNotEmpty()
    val retry = @Composable { variant: ButtonVariant, size: ButtonSize ->
        KomiButton({ viewModel.onAction(StarredReposAction.OnRetrySync) }, stringResource(Texts.retry), variant = variant, size = size)
    }

    Screen(
        title = "${stringResource(Texts.starred_repositories)} | Komi Store",
        topBar = {
            KomiTopBar(
                stringResource(Texts.starred_repositories),
                subtitle = state.lastSyncSubtitle,
                compact = true,
                backTo = SiteRoutes.PROFILE,
                actions =
                    if (!state.isSyncing && !hasRepos) {
                        null
                    } else {
                        {
                            if (state.isSyncing) CircularProgress(24.px)
                            if (hasRepos) {
                                SortMenu(StarredSortRule.entries, state.sortRule, { it.label }) {
                                    viewModel.onAction(StarredReposAction.OnSortRuleSelected(it))
                                }
                            }
                        }
                    },
            )
        },
    ) {
        when {
            !state.isAuthenticated ->
                NoStars(stringResource(Texts.sign_in_required), stringResource(Texts.sign_in_with_github_for_stars)) {
                    KomiLinkButton(SiteRoutes.SIGN_IN, stringResource(Texts.sign_in_with_github))
                }
            state.isLoading -> Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).toAttrs()) { LoadingIndicator() }
            !hasRepos && !state.isSyncing ->
                NoStars(stringResource(Texts.no_starred_repos), stringResource(Texts.star_repos_hint)) {
                    if (state.errorMessage != null) retry(ButtonVariant.Primary, ButtonSize.Md)
                }
            else -> StarredList(state, viewModel::onAction)
        }
        state.errorMessage?.let { SyncError(it, { viewModel.onAction(StarredReposAction.OnDismissError) }) { retry(ButtonVariant.Text, ButtonSize.Sm) } }
    }
}

@Composable
private fun NoStars(
    title: String,
    message: String,
    action: @Composable () -> Unit,
) {
    Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).padding(32.px).toAttrs()) {
        KomiIcon(Icons.Filled.Star, Modifier.color(Palette.OnSurfaceVariant.value()), 64.px)
        KomiText(title, Modifier.margin(top = 16.px, bottom = 8.px), TextRole.CardTitle, tag = "h2")
        KomiText(message, Modifier.margin(bottom = 16.px), color = Palette.OnSurfaceVariant.value(), tag = "p")
        action()
    }
}

@Composable
private fun StarredList(
    state: StarredReposState,
    onAction: (StarredReposAction) -> Unit,
) {
    if (state.starredRepositories.isNotEmpty()) RepoSearch(state.searchQuery) { onAction(StarredReposAction.OnSearchChange(it)) }
    if (state.notInstallableCount > 0) {
        Div(Modifier.position(Position.Relative).padding(top = 12.px, leftRight = 8.px).toAttrs()) {
            NotInstallableHint(state.notInstallableCount, state.showAllStarred) { onAction(StarredReposAction.OnToggleShowAllStarred) }
        }
    }
    SavedRepoGrid(state.filteredRepositories, { it.repoId }) { repo ->
        StarredCard(repo) { onAction(StarredReposAction.OnToggleFavorite(repo)) }
    }
}

@Composable
private fun StarredCard(
    repo: StarredRepositoryUi,
    onToggleFavorite: () -> Unit,
) {
    Article(surface().then(pressable()).innerPadding(16, 16).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).toAttrs()) {
            SiteLink(SiteRoutes.developer(repo.repoOwner), OverCoverLink.ariaLabel(repo.repoOwner)) { Picture(repo.repoOwnerAvatarUrl, 36) }
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                H3 {
                    SiteLink(SiteRoutes.repo(repo.repoOwner, repo.repoName), CoverLinkStyle.toModifier()) {
                        KomiText(repo.repoName, role = TextRole.CardTitle, maxLines = 1, ellipsis = true, tag = "span")
                    }
                }
                SiteLink(SiteRoutes.developer(repo.repoOwner), OverCoverLink.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(4.px)) {
                    KomiText(repo.repoOwner, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true)
                    if (repo.isCurrentUserOwner) {
                        KomiIcon(Icons.Filled.Verified, Modifier.color(Palette.Primary.value()), 16.px, stringResource(Texts.self_owned_badge))
                    }
                }
            }
            FavoriteToggle(repo.isFavorite, onToggleFavorite, OverCoverLink)
        }
        repo.repoDescription?.let {
            KomiText(it, Modifier.margin(top = 10.px), color = Palette.OnSurfaceVariant.value(), maxLines = 3, ellipsis = true, tag = "p")
        }
        FactChips(
            listOfNotNull(
                CardFact(Icons.Filled.Star, formatCount(repo.stargazersCount)),
                CardFact(Icons.AutoMirrored.Filled.CallSplit, formatCount(repo.forksCount)),
                CardFact(Icons.Outlined.Warning, formatCount(repo.openIssuesCount)).takeIf { repo.openIssuesCount > 0 },
                repo.primaryLanguage?.let { CardFact(Icons.Filled.Code, it) },
            ),
            Modifier.margin(top = 12.px),
        ) {
            if (repo.isInstalled) TonalBadge(stringResource(Texts.installed))
            repo.latestRelease?.let { TonalBadge(it) }
        }
    }
}

/** The last sync failed: over the bottom of the list. */
@Composable
private fun SyncError(
    message: String,
    onDismiss: () -> Unit,
    retry: @Composable () -> Unit,
) {
    Div(Modifier.position(Position.Sticky).bottom(0.px).zIndex(5).padding(16.px).toAttrs()) {
        Div(
            surface(SurfaceElevation.Raised)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(8.px)
                .innerPadding(8, 8)
                .role("alert")
                .toAttrs(),
        ) {
            KomiText(message, Modifier.flex(1, 1, 0.px).margin(left = 8.px))
            retry()
            PlainButton(onDismiss, IconButtonStyle.toModifier().size(36.px).color(Palette.OnSurfaceVariant.value()).ariaLabel(stringResource(Texts.dismiss))) {
                KomiIcon(Icons.Filled.Close)
            }
        }
    }
}

@Composable
private fun NotInstallableHint(
    count: Int,
    showingAll: Boolean,
    onToggle: () -> Unit,
) {
    val text = if (showingAll) Plurals.starred_including_not_installable else Plurals.starred_hidden_not_installable
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).padding(leftRight = 8.px).toAttrs()) {
        KomiText(pluralStringResource(text, count, count), Modifier.flex(1, 1, 0.px), color = Palette.OnSurfaceVariant.value())
        KomiButton(
            onToggle,
            stringResource(if (showingAll) Texts.starred_installable_only else Texts.starred_show_all),
            variant = ButtonVariant.Text,
            size = ButtonSize.Sm,
        )
    }
}
