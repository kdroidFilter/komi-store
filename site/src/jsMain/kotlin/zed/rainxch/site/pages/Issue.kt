package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.repopages.domain.model.RepoIssueDetail
import zed.rainxch.repopages.presentation.issuedetail.IssueDetailAction
import zed.rainxch.repopages.presentation.issuedetail.IssueDetailEvent
import zed.rainxch.repopages.presentation.issuedetail.IssueDetailUiState
import zed.rainxch.repopages.presentation.issuedetail.IssueDetailViewModel
import zed.rainxch.site.components.ActionBarLift
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LookDivider
import zed.rainxch.site.components.Markdown
import zed.rainxch.site.components.NativeResizeObserver
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RepoPageError
import zed.rainxch.site.components.RepoPageLoading
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SurfaceElevation
import zed.rainxch.site.components.SurfacePaper
import zed.rainxch.site.components.ThreadAuthor
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.pressable
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.manga

/** An issue and its comments: `IssueDetailRoot` in the app. */
@Page("/repo/{owner}/{name}/issues/{number}")
@Composable
fun IssuePage() {
    val params = rememberPageContext().route.params
    val owner = params.getValue("owner")
    val name = params.getValue("name")
    val number = params.getValue("number").toIntOrNull() ?: 0
    val viewModel = siteViewModel<IssueDetailViewModel>(LocalPageEntry.current, owner, name, number)
    val state by viewModel.state.collectAsState()
    val error = state.errorMessage
    var composerHeight by remember { mutableStateOf(0) }
    ObserveEvents(viewModel.events) { if (it is IssueDetailEvent.OnMessage) Toasts.show(it.message) }

    Screen(
        title = "${state.detail?.title ?: "#$number"} · $owner/$name | Komi Store",
        topBar = {
            Div(Modifier.display(DisplayStyle.Contents).setVariable(ActionBarLift, composerHeight.px).toAttrs()) {
                KomiTopBar("#$number", compact = true, backTo = SiteRoutes.repo(owner, name, section = "issues"))
            }
        },
    ) {
        val detail = state.detail
        when {
            state.isLoading -> RepoPageLoading()
            error != null -> RepoPageError(error) { viewModel.onAction(IssueDetailAction.OnRetryClick) }
            detail != null ->
                Div(IssueLayoutStyle.toModifier().toAttrs()) {
                    IssueThread(detail, state, viewModel::onAction)
                    CommentComposer(state, viewModel::onAction) { composerHeight = it }
                }
        }
    }
}

/** The composer stays at the bottom of the window, under a short thread as over a long one. */
val IssueLayoutStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).minHeight(100.vh - 64.px) }
        manga { Modifier.minHeight(100.vh - 57.px) }
    }

@Composable
private fun IssueThread(
    detail: RepoIssueDetail,
    state: IssueDetailUiState,
    onAction: (IssueDetailAction) -> Unit,
) {
    Div(
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(12.px)
            .flexGrow(1)
            .padding(topBottom = 12.px, leftRight = 16.px)
            .toAttrs(),
    ) {
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(4.px).toAttrs()) {
            KomiText(detail.title, role = TextRole.CardTitle, tag = "h2")
            ThreadAuthor(detail.number, detail.authorLogin)
        }
        Article(surface().display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(10.px).innerPadding(14, 14).toAttrs()) {
            if (detail.bodyMarkdown.isBlank()) {
                KomiText(stringResource(Texts.repo_pages_issue_no_body), color = Palette.OnSurfaceVariant.value(), tag = "p")
            } else {
                Markdown(detail.bodyMarkdown)
            }
            ThumbChip(detail.reactionThumbsUp, !state.isReactingIssue) { onAction(IssueDetailAction.OnReactIssue) }
        }
        if (detail.comments.isNotEmpty()) {
            Div {
                LookDivider()
                KomiText(stringResource(Texts.repo_pages_issue_comments_section), Modifier.margin(top = 8.px), TextRole.CardTitle, tag = "h2")
            }
            detail.comments.forEach { comment ->
                key(comment.id) {
                    Article(surface().display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(6.px).innerPadding(14, 14).toAttrs()) {
                        KomiText(comment.authorLogin, role = TextRole.LabelSmall, tag = "h3")
                        Markdown(comment.bodyMarkdown)
                        ThumbChip(comment.reactionThumbsUp, comment.id !in state.reactingCommentIds) {
                            onAction(IssueDetailAction.OnReactComment(comment.id))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThumbChip(
    count: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    PlainButton(
        onClick,
        surface(SurfaceElevation.Raised)
            .then(pressable(SurfaceElevation.Raised))
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .alignSelf(AlignSelf.FlexStart)
            .gap(4.px)
            .innerPadding(5, 10),
        enabled,
    ) {
        KomiIcon(Icons.Filled.ThumbUp, Modifier.color(Palette.OnSurface.value()), 14.px, stringResource(Texts.cd_thumbs_up))
        if (count > 0) KomiText(count.toString(), role = TextRole.Caption, color = Palette.OnSurfaceVariant.value())
    }
}

@Composable
private fun CommentComposer(
    state: IssueDetailUiState,
    onAction: (IssueDetailAction) -> Unit,
    onHeight: (Int) -> Unit,
) {
    Div(
        surface(SurfaceElevation.Raised, SurfacePaper.Background)
            .position(Position.Sticky)
            .bottom(0.px)
            .zIndex(5)
            .innerPadding(8, 12)
            .toAttrs {
                ref { composer ->
                    val observer = NativeResizeObserver { onHeight(composer.offsetHeight) }
                    observer.observe(composer)
                    onDispose {
                        observer.disconnect()
                        onHeight(0)
                    }
                }
            },
    ) {
        if (!state.isLoggedIn) {
            KomiText(stringResource(Texts.repo_pages_comment_sign_in), Modifier.margin(8.px), color = Palette.OnSurfaceVariant.value(), tag = "p")
            return@Div
        }
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.FlexEnd).gap(8.px).toAttrs()) {
            KomiTextField(
                state.commentText,
                { onAction(IssueDetailAction.OnCommentChange(it)) },
                Modifier.flex(1, 1, 0.px),
                placeholder = stringResource(Texts.repo_pages_comment_hint),
                multiline = true,
                enabled = !state.isPostingComment,
            )
            KomiButton(
                { onAction(IssueDetailAction.OnPostComment) },
                stringResource(Texts.repo_pages_comment_send),
                enabled = !state.isPostingComment && state.commentText.isNotBlank(),
                loading = state.isPostingComment,
            )
        }
    }
}
