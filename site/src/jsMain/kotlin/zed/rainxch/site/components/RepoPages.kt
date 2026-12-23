package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.w3c.dom.HIGH
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.repopages.domain.model.AdvisorySeverity
import zed.rainxch.repopages.domain.model.IssueLabel
import zed.rainxch.repopages.domain.model.IssueState
import zed.rainxch.repopages.presentation.utils.labelRgb
import zed.rainxch.repopages.presentation.utils.severityText
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.Status
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded

/** What a list behind a repository shows in place of its items: it loads, it failed, it has none. */
class ListState(
    val loading: Boolean,
    val error: String?,
    val empty: Boolean,
    val emptyText: TextKey,
)

/** The list of the issues, or of the pull requests, of a repository: `IssuesScreen` and `PullsScreen`. */
@Composable
fun ThreadList(
    filter: IssueState,
    state: ListState,
    onFilter: (IssueState) -> Unit,
    onRetry: () -> Unit,
    content: @Composable () -> Unit,
) {
    UnderBar(Modifier.display(DisplayStyle.Flex).gap(8.px).padding(topBottom = 4.px, leftRight = 16.px)) {
        KomiChip(stringResource(Texts.repo_pages_issues_filter_open), kind = ChipKind.Filter, selected = filter == IssueState.OPEN) { onFilter(IssueState.OPEN) }
        KomiChip(stringResource(Texts.repo_pages_issues_filter_closed), kind = ChipKind.Filter, selected = filter == IssueState.CLOSED) { onFilter(IssueState.CLOSED) }
    }
    val error = state.error
    when {
        state.loading -> RepoPageLoading()
        error != null -> RepoPageError(error, onRetry)
        state.empty -> RepoPageNotice { KomiText(stringResource(state.emptyText), color = Palette.OnSurfaceVariant.value(), tag = "p") }
        else ->
            Div(
                Modifier
                    .position(Position.Relative)
                    .display(DisplayStyle.Flex)
                    .flexDirection(FlexDirection.Column)
                    .gap(8.px)
                    .padding(topBottom = 8.px, leftRight = 16.px)
                    .toAttrs(),
            ) { content() }
    }
}

@Composable
fun RepoPageLoading() = RepoPageNotice { LoadingIndicator() }

@Composable
fun RepoPageError(
    message: String,
    onRetry: () -> Unit,
) {
    RepoPageNotice {
        KomiText(message, Modifier.role("alert"), color = Palette.OnSurfaceVariant.value(), tag = "p")
        KomiButton(onRetry, stringResource(Texts.retry), variant = ButtonVariant.Tonal)
    }
}

@Composable
private fun RepoPageNotice(content: @Composable () -> Unit) {
    // The bar, and the filters under it
    Div(CenteredStyle.toModifier().minHeight(100.vh - 110.px).gap(12.px).padding(24.px).toAttrs()) { content() }
}

val ThreadDotStyle =
    CssStyle {
        base { Modifier.size(10.px).margin(top = 5.px).flexShrink(0) }
        classic { Modifier.borderRadius(50.percent) }
    }

/** An issue or a pull request, whose [status] is told by a color. */
@Composable
fun ThreadCard(
    href: String,
    number: Int,
    title: String,
    author: String,
    statusColor: CSSColorValue,
    status: String,
    isDraft: Boolean = false,
    labels: List<IssueLabel> = emptyList(),
) {
    Article(surface().then(pressable()).display(DisplayStyle.Flex).gap(12.px).innerPadding(14, 14).toAttrs()) {
        Div(ThreadDotStyle.toModifier().backgroundColor(statusColor).role("img").ariaLabel(status).toAttrs())
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(4.px).flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(6.px).toAttrs()) {
                if (isDraft) DraftTag()
                H2(Modifier.minWidth(0.px).toAttrs()) {
                    SiteLink(href, CoverLinkStyle.toModifier()) { KomiText(title, role = TextRole.ItemTitle, maxLines = 2, ellipsis = true, tag = "span") }
                }
            }
            ThreadAuthor(number, author, maxLines = 1)
            if (labels.isNotEmpty()) {
                Div(Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).gap(6.px).toAttrs()) { labels.take(6).forEach { LabelChip(it) } }
            }
        }
    }
}

@Composable
fun ThreadAuthor(
    number: Int,
    author: String,
    maxLines: Int = Int.MAX_VALUE,
) {
    KomiText(
        "#$number · ${stringResource(Texts.repo_pages_issue_opened_by, author)}",
        color = Palette.OnSurfaceVariant.value(),
        maxLines = maxLines,
        ellipsis = true,
    )
}

val ThreadTagStyle =
    CssStyle {
        base { Modifier.flexShrink(0).padding(topBottom = 2.px, leftRight = 8.px) }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
private fun DraftTag() {
    Div(ThreadTagStyle.toModifier().padding(topBottom = 1.px, leftRight = 6.px).backgroundColor(Palette.SurfaceContainerHigh.value()).toAttrs()) {
        KomiText(stringResource(Texts.repo_pages_pr_draft), role = TextRole.Caption, color = Palette.OnSurfaceVariant.value())
    }
}

@Composable
private fun LabelChip(label: IssueLabel) {
    val color = labelRgb(label.color)
    Div(ThreadTagStyle.toModifier().backgroundColor(rgb(color shr 16, color shr 8 and 255, color and 255).faded(18)).toAttrs()) {
        KomiText(label.name, role = TextRole.Caption, color = Palette.OnSurface.value())
    }
}

/** The severity of an advisory. */
@Composable
fun SeverityBadge(severity: AdvisorySeverity) {
    val color =
        when (severity) {
            AdvisorySeverity.CRITICAL -> Status.SeverityCritical
            AdvisorySeverity.HIGH -> Status.SeverityHigh
            AdvisorySeverity.MEDIUM -> Status.SeverityMedium
            AdvisorySeverity.LOW -> Status.SeverityLow
            AdvisorySeverity.UNKNOWN -> Status.SeverityUnknown
        }.value()
    Div(ThreadTagStyle.toModifier().backgroundColor(color.faded(16)).toAttrs()) {
        KomiText(stringResource(severity.severityText), role = TextRole.LabelSmall, color = color)
    }
}
