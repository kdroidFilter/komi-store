package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.active
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import kotlinx.coroutines.await
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.autoFocus
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.presentation.model.GithubRepoSummaryUi
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.search.presentation.SearchAction
import zed.rainxch.search.presentation.SearchEvent
import zed.rainxch.search.presentation.SearchState
import zed.rainxch.search.presentation.SearchViewModel
import zed.rainxch.search.presentation.model.ParsedGithubLink
import zed.rainxch.search.presentation.model.ProgrammingLanguageUi
import zed.rainxch.search.presentation.model.SearchSourceUi
import zed.rainxch.search.presentation.model.SortByUi
import zed.rainxch.search.presentation.utils.isEntirelyGithubUrls
import zed.rainxch.search.presentation.utils.label as name
import zed.rainxch.search.presentation.utils.parseGithubUrls
import zed.rainxch.site.components.ActionLink
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CardActions
import zed.rainxch.site.components.CardFeed
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.HiddenTitle
import zed.rainxch.site.components.IconButtonSize
import zed.rainxch.site.components.IconButtonStyle
import zed.rainxch.site.components.KomiBadge
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiFab
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiSearchBar
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.ListDetail
import zed.rainxch.site.components.LoadMoreMarker
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.PillButton
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RepoCard
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SiteLink
import zed.rainxch.site.components.StaggeredGrid
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.ariaPressed
import zed.rainxch.site.components.icon
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.pressable
import zed.rainxch.site.components.rememberBack
import zed.rainxch.site.components.rememberListDetail
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.isManga

/** Search: `SearchRoot` in the app. What was last searched is in the address, `?q=…`: Back returns to the search before. */
@Page
@Composable
fun SearchPage() {
    val viewModel = siteViewModel<SearchViewModel>()
    val state by viewModel.state.collectAsState()
    val ctx = rememberPageContext()
    val listDetail = rememberListDetail()
    val scope = rememberCoroutineScope()
    val query = ctx.route.queryParams["q"].orEmpty()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is SearchEvent.OnMessage -> Toasts.show(event.message)
            is SearchEvent.NavigateToRepo -> ctx.router.navigateTo(SiteRoutes.repo(event.owner, event.repo))
        }
    }
    LaunchedEffect(query) {
        if (query != viewModel.state.value.query) viewModel.onAction(if (query.isEmpty()) SearchAction.OnClearClick else SearchAction.OnHistoryItemClick(query))
    }
    val onAction: (SearchAction) -> Unit = { action ->
        viewModel.onAction(action)
        when (action) {
            SearchAction.OnSearchImeClick -> if (!isEntirelyGithubUrls(state.query)) listDetail.go("q" to state.query.trim().ifEmpty { null })
            is SearchAction.OnHistoryItemClick -> listDetail.go("q" to action.query)
            SearchAction.OnClearClick -> listDetail.go("q" to null)
            else -> Unit
        }
    }

    ListDetail(listDetail, narrow = true) {
        Screen(
            title = listOf(query, stringResource(Texts.bottom_nav_search_title), "Komi Store").filter { it.isNotEmpty() }.joinToString(" | "),
            topBar = {
                HiddenTitle(stringResource(Texts.bottom_nav_search_title))
                SearchBar(state, onAction)
            },
        ) {
            Div(Modifier.position(Position.Relative).padding(leftRight = 12.px).toAttrs()) {
                if (state.detectedLinks.isNotEmpty()) DetectedLinks(state.detectedLinks)
                Div(FilterStripStyle.toModifier().toAttrs()) {
                    DiscoveryPlatform.entries.forEach { platform ->
                        val selected = platform == state.selectedSearchPlatform
                        PillButton(
                            if (platform == DiscoveryPlatform.All) stringResource(Texts.category_all) else platform.label,
                            { onAction(SearchAction.OnPlatformTypeSelected(platform)) },
                            Modifier.ariaPressed(selected),
                            selected,
                            icon = platform.icon,
                        )
                    }
                }
                ActiveFilters(state, onAction)
                Results(state, onAction, listDetail::show)
            }
            KomiFab(Icons.Filled.Link, stringResource(Texts.open_github_link), { scope.launch { openCopiedLink(onAction) } }, showLabel = true)
        }
    }
    SearchSheets(state, onAction)
}

/** The view model reads the clipboard at once: a page has to ask for it. */
private suspend fun openCopiedLink(onAction: (SearchAction) -> Unit) {
    val text = runCatching { window.navigator.clipboard.readText().await() }.getOrDefault("")
    val links = parseGithubUrls(text)
    onAction(
        when (links.size) {
            0 -> SearchAction.OnFabClick
            1 -> SearchAction.OpenGithubLink(links.first().owner, links.first().repo)
            else -> SearchAction.OnSearchChange(text)
        },
    )
}

@Composable
private fun SearchBar(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
) {
    val active = state.activeFilterCount
    KomiSearchBar(
        // The sidebar of a computer holds Search; on a phone it is over a tab
        leading =
            if (WindowSize.isDesktop()) {
                null
            } else {
                { KomiIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Texts.navigate_back), rememberBack(SiteRoutes.EXPLORE)) }
            },
        actions = {
            Div(Modifier.position(Position.Relative).toAttrs()) {
                KomiIconButton(
                    Icons.Rounded.FilterList,
                    stringResource(Texts.search_filters_button),
                    { onAction(SearchAction.OnToggleFiltersSheet) },
                    variant = if (active > 0) ButtonVariant.Primary else ButtonVariant.Tonal,
                    size = IconButtonSize.Lg,
                )
                if (active > 0) KomiBadge(active, Modifier.thenUnless(isManga()) { Modifier.top((-2).px).right(autoLength).left(36.px) }, neutral = true, corner = true)
            }
        },
    ) {
        KomiTextField(
            state.query,
            { onAction(SearchAction.OnSearchChange(it)) },
            Modifier.role("search"),
            placeholder = stringResource(Texts.search_repositories_hint),
            leadingIcon = Icons.Rounded.Search,
            onClear = { onAction(SearchAction.OnClearClick) },
            autoFocus = state.query.isEmpty(),
            type = InputType.Search,
            onCommit = { onAction(SearchAction.OnSearchImeClick) },
        )
    }
}

val FilterStripStyle =
    CssStyle.base {
        Modifier
            .display(DisplayStyle.Flex)
            .gap(8.px)
            .padding(topBottom = 4.px)
            .overflow { x(Overflow.Auto) }
            .styleModifier { property("scrollbar-width", "none") } // no type for `scrollbar-width`
    }

/** The filters set in the sheet: a click on one removes it. */
@Composable
private fun ActiveFilters(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
) {
    val filters =
        buildList<Triple<String, IconData?, SearchAction>> {
            if (state.selectedSource != SearchSourceUi.GitHub) {
                add(Triple(state.selectedSource.label, null, SearchAction.OnSourceSelected(SearchSourceUi.GitHub)))
            }
            if (state.selectedLanguage != ProgrammingLanguageUi.All) {
                add(Triple(stringResource(state.selectedLanguage.name()), Icons.Outlined.KeyboardArrowDown, SearchAction.OnLanguageSelected(ProgrammingLanguageUi.All)))
            }
            if (state.selectedSortBy != SortByUi.BestMatch) {
                add(Triple(stringResource(state.selectedSortBy.name()), Icons.AutoMirrored.Filled.Sort, SearchAction.OnSortBySelected(SortByUi.BestMatch)))
            }
        }
    if (filters.isEmpty()) return
    val clear = stringResource(Texts.search_clear_filter_cd)
    Div(FilterStripStyle.toModifier().toAttrs()) {
        filters.forEach { (label, icon, remove) ->
            PillButton(label, { onAction(remove) }, Modifier.ariaLabel("$label, $clear"), selected = true, icon = icon, trailingIcon = Icons.Filled.Close)
        }
    }
}

@Composable
private fun DetectedLinks(links: List<ParsedGithubLink>) {
    Div(Modifier.padding(bottom = 8.px).toAttrs()) {
        KomiText(stringResource(Texts.detected_links), Modifier.padding(bottom = 6.px), TextRole.Overline, Palette.OnSurfaceVariant.value(), tag = "h2")
        links.forEach { link ->
            SiteLink(
                SiteRoutes.repo(link.owner, link.repo),
                surface()
                    .then(pressable())
                    .margin(topBottom = 3.px)
                    .innerPadding(12, 14)
                    .display(DisplayStyle.Flex)
                    .alignItems(AlignItems.Center)
                    .gap(10.px),
            ) {
                KomiIcon(Icons.Filled.Link, Modifier.color(Palette.Primary.value()), 18.px)
                KomiText("${link.owner}/${link.repo}", Modifier.flex(1, 1, 0.px), TextRole.Label)
                KomiText(stringResource(Texts.open_in_app), role = TextRole.Overline, color = Palette.Primary.value())
            }
        }
    }
}

@Composable
private fun Results(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
    onOpen: (GithubRepoSummaryUi) -> Unit,
) {
    val empty = state.repositories.isEmpty()
    val allSeen = !empty && state.visibleRepos.isEmpty() && state.isHideSeenEnabled
    Div(Modifier.height(6.px).toAttrs())
    state.totalCount?.let {
        KomiText(stringResource(Texts.results_found, it), Modifier.padding(bottom = 6.px), TextRole.LabelSmall, Palette.OnSurfaceVariant.value(), tag = "p")
    }
    if (state.query.isBlank() && empty && state.recentSearches.isNotEmpty() && !state.isLoading) SearchHistory(state.recentSearches, onAction)

    when {
        state.isLoading && empty -> Centered { CircularProgress() }

        state.errorMessage != null && empty ->
            Centered {
                KomiText(state.errorMessage!!, tag = "p")
                KomiButton({ onAction(SearchAction.Retry) }, stringResource(Texts.retry))
            }

        empty && !state.isLoadingMore && state.query.isNotBlank() && !state.hasMorePages ->
            Centered {
                KomiText(stringResource(Texts.no_repositories_found), tag = "p")
                if (state.passthroughAttempted != true) ExploreButton(state.exploreStatus, onAction)
            }

        allSeen && state.hasMorePages ->
            Centered {
                CircularProgress()
                KomiText(stringResource(Texts.searching_for_unseen_repos), color = Palette.Outline.value(), tag = "p")
            }

        allSeen ->
            Centered {
                KomiText(stringResource(Texts.search_results_hidden_by_seen_filter), tag = "p")
                KomiButton({ onAction(SearchAction.OnDisableHideSeenForResults) }, stringResource(Texts.show_all_results))
            }
    }
    if (state.visibleRepos.isNotEmpty()) {
        Div(Modifier.padding(top = 12.px, bottom = 88.px).toAttrs()) {
            StaggeredGrid(state.visibleRepos, if (state.isGridLayout) 260 else 550, { it.repository.id }) { _, card ->
                RepoCard(
                    card,
                    onOpen,
                    CardFeed.Plain,
                    compact = state.isGridLayout,
                    actions =
                        CardActions(
                            onShare = { onAction(SearchAction.OnShareClick(card.repository)) },
                            onToggleSeen = {
                                onAction(if (card.isSeen) SearchAction.OnMarkAsUnseen(card.repository.id) else SearchAction.OnMarkAsSeen(card.repository))
                            },
                            onHide = { onAction(SearchAction.OnHideRepository(card.repository)) },
                        ),
                )
            }
            if (state.isLoadingMore) CircularProgress(24.px, Modifier.margin(topBottom = 16.px, leftRight = autoLength))
            if (!state.isLoading && !state.isLoadingMore && state.query.isNotBlank()) ExploreButton(state.exploreStatus, onAction)
        }
    }
    if (!empty && state.hasMorePages && !state.isLoading && !state.isLoadingMore && state.errorMessage == null) {
        LoadMoreMarker(state.repositories.size) { onAction(SearchAction.LoadMore) }
    }
}

/** What stands in the middle of the room the results would take. */
@Composable
private fun Centered(content: @Composable () -> Unit) {
    Div(CenteredStyle.toModifier().gap(8.px).minHeight(100.vh - 180.px).toAttrs()) { content() }
}

@Composable
private fun ExploreButton(
    status: SearchState.ExploreStatus,
    onAction: (SearchAction) -> Unit,
) {
    Div(CenteredStyle.toModifier().padding(topBottom = 8.px, leftRight = 16.px).toAttrs()) {
        when (status) {
            SearchState.ExploreStatus.IDLE ->
                KomiButton(
                    { onAction(SearchAction.ExploreFromGithub) },
                    stringResource(Texts.fetch_more_from_github),
                    variant = ButtonVariant.Outline,
                    leadingIcon = Icons.Outlined.TravelExplore,
                )

            SearchState.ExploreStatus.LOADING ->
                KomiButton({}, stringResource(Texts.fetching_from_github), variant = ButtonVariant.Outline, enabled = false, loading = true)

            SearchState.ExploreStatus.EXHAUSTED -> KomiText(stringResource(Texts.no_more_github_results), color = Palette.Outline.value(), tag = "p")
        }
    }
}

val HistoryRowStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center) }
        classic { Modifier.borderRadius(16.px) }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":hover") { Modifier.backgroundColor(Palette.OnSurface.value().faded(8)) }
    }

@Composable
private fun SearchHistory(
    searches: List<String>,
    onAction: (SearchAction) -> Unit,
) {
    Div(
        Modifier
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .justifyContent(JustifyContent.SpaceBetween)
            .padding(leftRight = 4.px)
            .toAttrs(),
    ) {
        KomiText(stringResource(Texts.recent_searches), role = TextRole.SectionTitle, color = Palette.OnSurfaceVariant.value(), tag = "h2")
        KomiButton({ onAction(SearchAction.OnClearAllHistory) }, stringResource(Texts.clear_all_history), variant = ButtonVariant.Text, size = ButtonSize.Sm)
    }
    val remove = stringResource(Texts.remove_search_history_item)
    Ul(Modifier.listStyle(ListStyleType.None).padding(0.px).toAttrs()) {
        searches.forEach { search ->
            key(search) {
                Li(HistoryRowStyle.toModifier().toAttrs()) {
                    ActionLink(
                        SiteRoutes.search(search),
                        { onAction(SearchAction.OnHistoryItemClick(search)) },
                        Modifier
                            .flex(1, 1, 0.px)
                            .minWidth(0.px)
                            .display(DisplayStyle.Flex)
                            .alignItems(AlignItems.Center)
                            .gap(12.px)
                            .padding(top = 12.px, bottom = 12.px, left = 8.px),
                    ) {
                        KomiIcon(Icons.Filled.History, Modifier.color(Palette.OnSurfaceVariant.value()), 20.px)
                        KomiText(search, Modifier.flex(1, 1, 0.px), maxLines = 1, ellipsis = true)
                    }
                    PlainButton(
                        { onAction(SearchAction.OnRemoveHistoryItem(search)) },
                        IconButtonStyle
                            .toModifier()
                            .size(24.px)
                            .margin(right = 8.px, left = 12.px)
                            .color(Palette.OnSurfaceVariant.value())
                            .ariaLabel("$remove: $search"),
                    ) { KomiIcon(Icons.Filled.Close, size = 16.px) }
                }
            }
        }
    }
}
