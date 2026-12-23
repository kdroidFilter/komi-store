package zed.rainxch.site.pages.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.details.presentation.about.DetailsAboutViewModel
import zed.rainxch.details.presentation.markdownviewer.MarkdownViewerViewModel
import zed.rainxch.details.presentation.model.TranslatableText
import zed.rainxch.details.presentation.utils.ReadmeLink
import zed.rainxch.details.presentation.utils.readmeLinks
import zed.rainxch.details.presentation.whatsnew.DetailsWhatsNewViewModel
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.FrameStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LoadingIndicator
import zed.rainxch.site.components.Markdown
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.ShownRepo
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

/** The address of a repository's page, `/repo/{owner}/{name}…`. */
@Composable
internal fun repoOfAddress(): ShownRepo {
    val route = rememberPageContext().route
    return ShownRepo(route.params.getValue("owner"), route.params.getValue("name"), route.queryParams["host"])
}

@Page("/repo/{owner}/{name}")
@Composable
fun RepoPage() = RepoDetails(repoOfAddress())

/** The readme and its translation: `AboutRoot`. `?translate=fr` asks for one. */
@Page("/repo/{owner}/{name}/about")
@Composable
fun RepoAboutPage() {
    val repo = repoOfAddress()
    val viewModel = siteViewModel<DetailsAboutViewModel>(LocalPageEntry.current, NO_ID, repo.owner, repo.name, repo.host)
    val state by viewModel.state.collectAsState()
    val router = rememberPageContext().router
    val asked = rememberPageContext().route.queryParams["translate"]
    LaunchedEffect(asked, state.readmeMarkdown.isNotBlank()) {
        if (asked != null && state.readmeMarkdown.isNotBlank()) viewModel.translate(asked)
    }
    TextScreen(repo.name, SiteRoutes.repo(repo.owner, repo.name, repo.host), state.isLoading, state.errorMessage, viewModel::retry) {
        KomiText(stringResource(Texts.details_about_screen_title), role = TextRole.ScreenTitle, tag = "h1")
        state.readmeLanguage?.let { KomiText(it, Modifier.margin(top = (-2).px), TextRole.Caption, Palette.OnSurfaceVariant.value()) }
        Div(Modifier.margin(topBottom = 4.px).toAttrs()) { TranslationCard(state.translation, state.deviceLanguageCode, viewModel) }
        TranslatableMarkdown(state.displayedMarkdown, viewModel) { router.navigateTo(SiteRoutes.markdown(it)) }
    }
    if (state.isLanguagePickerVisible) {
        val selected = state.translation.targetLanguageCode ?: state.deviceLanguageCode
        LanguageSheet(state.languagePickerQuery, state.filteredLanguages, selected, state.deviceLanguageCode, viewModel)
    }
}

/** The notes of every release: `WhatsNewRoot`. */
@Page("/repo/{owner}/{name}/whats-new")
@Composable
fun RepoWhatsNewPage() {
    val repo = repoOfAddress()
    val viewModel = siteViewModel<DetailsWhatsNewViewModel>(LocalPageEntry.current, NO_ID, repo.owner, repo.name, repo.host)
    val state by viewModel.state.collectAsState()
    TextScreen(repo.name, SiteRoutes.repo(repo.owner, repo.name, repo.host), state.isLoading, state.errorMessage, viewModel::retry, gap = 20) {
        KomiText(stringResource(Texts.details_whats_new_screen_title), role = TextRole.ScreenTitle, tag = "h1")
        TranslationCard(state.translation, state.deviceLanguageCode, viewModel)
        state.releases.forEach { release ->
            Article {
                ReleaseTitle(release.tagName, release.publishedDate, FrameStyle.toModifier().margin(bottom = 18.px))
                Markdown(readable(release.body))
            }
        }
    }
    if (state.isLanguagePickerVisible) {
        val selected = state.translation.targetLanguageCode ?: state.deviceLanguageCode
        LanguageSheet(state.languagePickerQuery, state.filteredLanguages, selected, state.deviceLanguageCode, viewModel)
    }
}

/** A Markdown file a readme links to: `MarkdownViewerRoot`, at `/document?url=…`. */
@Page("/document")
@Composable
fun DocumentPage() {
    val url = rememberPageContext().route.queryParams["url"].orEmpty()
    val viewModel = siteViewModel<MarkdownViewerViewModel>(LocalPageEntry.current, url)
    val state by viewModel.state.collectAsState()
    val router = rememberPageContext().router
    TextScreen(state.filename, SiteRoutes.EXPLORE, state.isLoading, state.errorMessage, viewModel::retry) {
        TranslationCard(state.translation, state.deviceLanguageCode, viewModel)
        if (state.isReadyToRender) {
            TranslatableMarkdown(state.markdownChunks.joinToString("\n\n"), viewModel) { router.navigateTo(SiteRoutes.markdown(it)) }
        } else {
            Div(CenteredStyle.toModifier().padding(top = 32.px).toAttrs()) { CircularProgress(32.px) }
        }
    }
    if (state.isLanguagePickerVisible) {
        val selected = state.translation.targetLanguageCode ?: state.deviceLanguageCode
        LanguageSheet(state.languagePickerQuery, state.filteredLanguages, selected, state.deviceLanguageCode, viewModel)
    }
}

@Composable
private fun TextScreen(
    title: String,
    backTo: String,
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    gap: Int = 8,
    content: @Composable () -> Unit,
) {
    Screen(title = "$title | Komi Store", topBar = { KomiTopBar(title, backTo = backTo) }) {
        when {
            isLoading -> Div(CenteredStyle.toModifier().minHeight(70.vh).toAttrs()) { LoadingIndicator() }

            error != null ->
                Div(CenteredStyle.toModifier().minHeight(70.vh).gap(8.px).toAttrs()) {
                    KomiText(error, color = Palette.Error.value())
                    KomiButton(onRetry, stringResource(Texts.retry), variant = ButtonVariant.Text, size = ButtonSize.Sm)
                }

            else ->
                Div(
                    Modifier
                        .position(Position.Relative)
                        .display(DisplayStyle.Flex)
                        .flexDirection(FlexDirection.Column)
                        .gap(gap.px)
                        .padding(topBottom = 12.px, leftRight = 16.px)
                        .toAttrs(),
                ) { content() }
        }
    }
}

/** A text whose links to its translations translate it here, and whose documents open in the site. */
@Composable
private fun TranslatableMarkdown(
    markdown: String,
    text: TranslatableText,
    onDocument: (String) -> Unit,
) {
    Markdown(
        readable(markdown),
        onLink = { url ->
            when (val link = readmeLinks(url).firstOrNull()) {
                ReadmeLink.Original -> text.clearTranslation()
                is ReadmeLink.Translation -> text.translate(link.languageCode)
                is ReadmeLink.Document -> onDocument(link.url)
                null -> Unit
            }
            readmeLinks(url).isNotEmpty()
        },
    )
}
