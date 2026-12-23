package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.core.Page
import org.jetbrains.compose.web.dom.Code
import zed.rainxch.core.domain.utils.RepoIdCodec
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.favourites.presentation.FavouritesAction
import zed.rainxch.favourites.presentation.FavouritesViewModel
import zed.rainxch.favourites.presentation.model.FavouritesSortRule
import zed.rainxch.site.components.CardFact
import zed.rainxch.site.components.FavoriteToggle
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.RepoSearch
import zed.rainxch.site.components.SavedRepoCard
import zed.rainxch.site.components.SavedRepoGrid
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SortMenu
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette

/** `FavouritesRoot` in the app. */
@Page
@Composable
fun FavouritesPage() {
    val viewModel = siteViewModel<FavouritesViewModel>()
    val state by viewModel.state.collectAsState()

    Screen(
        title = "${stringResource(Texts.favourites)} | Komi Store",
        topBar = {
            KomiTopBar(
                stringResource(Texts.favourites),
                compact = true,
                backTo = SiteRoutes.PROFILE,
                actions =
                    if (state.favouriteRepositories.isEmpty()) {
                        null
                    } else {
                        {
                            SortMenu(FavouritesSortRule.entries, state.sortRule, { it.label }) {
                                viewModel.onAction(FavouritesAction.OnSortRuleSelected(it))
                            }
                        }
                    },
            )
        },
    ) {
        if (state.favouriteRepositories.isNotEmpty()) {
            RepoSearch(state.searchQuery) { viewModel.onAction(FavouritesAction.OnSearchChange(it)) }
        }
        SavedRepoGrid(state.filteredRepositories, { it.repoId }) { repo ->
            SavedRepoCard(
                repo.repoOwner,
                repo.repoOwnerAvatarUrl,
                repo.repoName,
                repo.repoDescription,
                SiteRoutes.repo(repo.repoOwner, repo.repoName, RepoIdCodec.sourceHostOf(repo.repoId, repo.repoUrl)),
                listOfNotNull(
                    repo.primaryLanguage?.let { CardFact(Icons.Filled.Code, it) },
                    repo.latestRelease?.let { CardFact(Icons.Filled.NewReleases, it, Palette.Primary.value()) },
                    CardFact(Icons.Filled.CalendarToday, repo.addedAtFormatter),
                ),
                repo.isCurrentUserOwner,
            ) { FavoriteToggle(true, { viewModel.onAction(FavouritesAction.OnToggleFavorite(repo)) }, it) }
        }
    }
}
