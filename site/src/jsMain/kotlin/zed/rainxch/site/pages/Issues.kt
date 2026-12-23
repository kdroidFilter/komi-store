package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import org.jetbrains.compose.web.attributes.autoFocus
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.repopages.domain.model.IssueState
import zed.rainxch.repopages.presentation.issues.IssuesAction
import zed.rainxch.repopages.presentation.issues.IssuesEvent
import zed.rainxch.repopages.presentation.issues.IssuesUiState
import zed.rainxch.repopages.presentation.issues.IssuesViewModel
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiFab
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.ListState
import zed.rainxch.site.components.LoadMoreMarker
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.ThreadCard
import zed.rainxch.site.components.ThreadList
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Status
import zed.rainxch.site.theme.isManga

/** The issues of a repository: `IssuesRoot` in the app. */
@Page("/repo/{owner}/{name}/issues")
@Composable
fun IssuesPage() {
    val params = rememberPageContext().route.params
    val owner = params.getValue("owner")
    val name = params.getValue("name")
    val viewModel = siteViewModel<IssuesViewModel>(LocalPageEntry.current, owner, name)
    val state by viewModel.state.collectAsState()
    val title = stringResource(Texts.repo_pages_issues_title)
    val fab: (@Composable () -> Unit)? =
        if (state.isLoading || state.errorMessage != null) {
            null
        } else {
            { KomiFab(Icons.Filled.Add, stringResource(Texts.repo_pages_new_issue), { viewModel.onAction(IssuesAction.OnOpenNewIssue) }, showLabel = true) }
        }
    ObserveEvents(viewModel.events) { if (it is IssuesEvent.OnMessage) Toasts.show(it.message) }

    Screen(
        title = "$title · $owner/$name | Komi Store",
        topBar = { KomiTopBar(title, compact = true, backTo = SiteRoutes.repo(owner, name), fab = fab) },
    ) {
        val empty = if (state.filter == IssueState.OPEN) Texts.repo_pages_issues_empty_open else Texts.repo_pages_issues_empty_closed
        ThreadList(
            state.filter,
            ListState(state.isLoading, state.errorMessage, state.issues.isEmpty(), empty),
            onFilter = { viewModel.onAction(IssuesAction.OnFilterChange(it)) },
            onRetry = { viewModel.onAction(IssuesAction.OnRetry) },
        ) {
            state.issues.forEach { issue ->
                key(issue.issueId) {
                    val open = issue.state == IssueState.OPEN
                    ThreadCard(
                        SiteRoutes.issue(owner, name, issue.issueId),
                        issue.issueId,
                        issue.title,
                        issue.authorLogin,
                        (if (open) Status.IssueOpen else Status.IssueClosed).value(),
                        stringResource(if (open) Texts.repo_pages_issues_filter_open else Texts.repo_pages_issues_filter_closed),
                        labels = issue.labels,
                    )
                }
            }
            if (!state.endReached && !state.isLoadingMore) LoadMoreMarker(state.issues.size) { viewModel.onAction(IssuesAction.OnLoadMore) }
            if (state.isLoadingMore) CircularProgress(24.px, Modifier.margin(topBottom = 16.px, leftRight = autoLength))
        }
        if (isManga()) fab?.invoke()
    }
    if (state.showNewIssueSheet) NewIssueSheet(state, viewModel::onAction)
}

@Composable
private fun NewIssueSheet(
    state: IssuesUiState,
    onAction: (IssuesAction) -> Unit,
) {
    KomiSheet({ onAction(IssuesAction.OnDismissNewIssue) }, title = stringResource(Texts.repo_pages_new_issue)) {
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(12.px).padding(leftRight = 16.px, bottom = 24.px).toAttrs()) {
            KomiTextField(
                state.newIssueTitle,
                { onAction(IssuesAction.OnNewIssueTitleChange(it)) },
                placeholder = stringResource(Texts.repo_pages_new_issue_title_hint),
                enabled = !state.isCreatingIssue,
                autoFocus = true,
            )
            KomiTextField(
                state.newIssueBody,
                { onAction(IssuesAction.OnNewIssueBodyChange(it)) },
                placeholder = stringResource(Texts.repo_pages_new_issue_body_hint),
                multiline = true,
                enabled = !state.isCreatingIssue,
            )
            KomiButton(
                { onAction(IssuesAction.OnSubmitNewIssue) },
                stringResource(Texts.repo_pages_new_issue_submit),
                Modifier.alignSelf(AlignSelf.FlexEnd),
                enabled = !state.isCreatingIssue && state.newIssueTitle.isNotBlank(),
                loading = state.isCreatingIssue,
            )
        }
    }
}
