package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import org.jetbrains.compose.web.css.*
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.repopages.domain.model.IssueState
import zed.rainxch.repopages.domain.model.PullRequestState
import zed.rainxch.repopages.presentation.pulls.PullsAction
import zed.rainxch.repopages.presentation.pulls.PullsViewModel
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.ListState
import zed.rainxch.site.components.LoadMoreMarker
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.ThreadCard
import zed.rainxch.site.components.ThreadList
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Status

/** The pull requests of a repository: `PullsRoot` in the app. */
@Page("/repo/{owner}/{name}/pulls")
@Composable
fun PullsPage() {
    val params = rememberPageContext().route.params
    val owner = params.getValue("owner")
    val name = params.getValue("name")
    val viewModel = siteViewModel<PullsViewModel>(LocalPageEntry.current, owner, name)
    val state by viewModel.state.collectAsState()
    val title = stringResource(Texts.repo_pages_pulls_title)

    Screen(
        title = "$title · $owner/$name | Komi Store",
        topBar = { KomiTopBar(title, compact = true, backTo = SiteRoutes.repo(owner, name)) },
    ) {
        val empty = if (state.filter == IssueState.OPEN) Texts.repo_pages_pulls_empty_open else Texts.repo_pages_pulls_empty_closed
        ThreadList(
            state.filter,
            ListState(state.isLoading, state.errorMessage, state.pulls.isEmpty(), empty),
            onFilter = { viewModel.onAction(PullsAction.OnFilterChange(it)) },
            onRetry = { viewModel.onAction(PullsAction.OnRetry) },
        ) {
            state.pulls.forEach { pull ->
                key(pull.number) {
                    val color =
                        when (pull.state) {
                            PullRequestState.OPEN -> Status.PullOpen
                            PullRequestState.MERGED -> Status.PullMerged
                            PullRequestState.CLOSED -> Status.PullClosed
                        }
                    ThreadCard(
                        SiteRoutes.issue(owner, name, pull.number),
                        pull.number,
                        pull.title,
                        pull.authorLogin,
                        color.value(),
                        pull.state.name.lowercase(),
                        pull.isDraft,
                    )
                }
            }
            if (!state.endReached && !state.isLoadingMore) LoadMoreMarker(state.pulls.size) { viewModel.onAction(PullsAction.OnLoadMore) }
            if (state.isLoadingMore) CircularProgress(24.px, Modifier.margin(topBottom = 16.px, leftRight = autoLength))
        }
    }
}
