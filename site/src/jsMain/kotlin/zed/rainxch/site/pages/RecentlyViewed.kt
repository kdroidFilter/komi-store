package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.core.Page
import org.jetbrains.compose.web.dom.Code
import zed.rainxch.core.domain.utils.RepoIdCodec
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.recentlyviewed.presentation.RecentlyViewedAction
import zed.rainxch.recentlyviewed.presentation.RecentlyViewedViewModel
import zed.rainxch.site.components.CardFact
import zed.rainxch.site.components.IconButtonSize
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.SavedRepoCard
import zed.rainxch.site.components.SavedRepoGrid
import zed.rainxch.site.components.Screen
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource

/** `RecentlyViewedRoot` in the app. */
@Page("/recent")
@Composable
fun RecentlyViewedPage() {
    val viewModel = siteViewModel<RecentlyViewedViewModel>()
    val state by viewModel.state.collectAsState()

    Screen(
        title = "${stringResource(Texts.recently_viewed)} | Komi Store",
        topBar = { KomiTopBar(stringResource(Texts.recently_viewed), compact = true, backTo = SiteRoutes.PROFILE) },
    ) {
        SavedRepoGrid(state.repositories, { it.repoId }) { repo ->
            SavedRepoCard(
                repo.repoOwner,
                repo.repoOwnerAvatarUrl,
                repo.repoName,
                repo.repoDescription,
                SiteRoutes.repo(repo.repoOwner, repo.repoName, RepoIdCodec.sourceHostOf(repo.repoId, repo.repoUrl)),
                listOfNotNull(
                    repo.primaryLanguage?.let { CardFact(Icons.Filled.Code, it) },
                    CardFact(Icons.Outlined.Schedule, repo.viewedAtFormatted),
                ),
            ) {
                KomiIconButton(
                    Icons.Outlined.Close,
                    stringResource(Texts.recently_viewed_remove_cd),
                    { viewModel.onAction(RecentlyViewedAction.OnRemoveFromHistory(repo)) },
                    it,
                    size = IconButtonSize.Sm,
                )
            }
        }
    }
}
