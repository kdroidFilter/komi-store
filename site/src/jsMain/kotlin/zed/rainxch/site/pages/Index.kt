package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.core.Page
import kotlinx.browser.window
import kotlinx.coroutines.flow.map
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.feed.presentation.FeedAction
import zed.rainxch.feed.presentation.FeedEvent
import zed.rainxch.feed.presentation.FeedState
import zed.rainxch.feed.presentation.FeedViewModel
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CardActions
import zed.rainxch.site.components.CardFeed
import zed.rainxch.site.components.ChipRow
import zed.rainxch.site.components.DiscoveryFeed
import zed.rainxch.site.components.FeedBarActions
import zed.rainxch.site.components.FeedChip
import zed.rainxch.site.components.FeedStatus
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.ListDetail
import zed.rainxch.site.components.Notice
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.RepoCard
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.rememberListDetail
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.isManga

/** Explore: `FeedRoot` in the app. */
@Page
@Composable
fun ExplorePage() {
    val viewModel = siteViewModel<FeedViewModel>()
    val state by viewModel.state.collectAsState()
    val listDetail = rememberListDetail()
    val desktop = WindowSize.isDesktop()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is FeedEvent.OnMessage -> Toasts.show(event.message)
            FeedEvent.OnScrollToTop -> window.scrollTo(0.0, 0.0)
        }
    }
    ListDetail(listDetail) {
        Screen(
            title = "Komi Store",
            topBar = {
                KomiTopBar(
                    title = stringResource(Texts.feed_masthead_title),
                    titleAccent = stringResource(Texts.feed_masthead_title_accent),
                    subtitle = stringResource(Texts.feed_masthead_subtitle).takeIf { isManga() },
                    actions = if (desktop) null else ({ FeedBarActions(state.selectedPlatform) { viewModel.onAction(FeedAction.OnPlatformSelected(it)) } }),
                    // The sidebar has the categories
                    below = {
                        if (!desktop) {
                            ChipRow(
                                state.categories.map { category ->
                                    FeedChip(stringResource(category.label), category == state.selectedCategory) {
                                        viewModel.onAction(FeedAction.OnCategorySelected(category))
                                    }
                                },
                            )
                        }
                    },
                )
            },
        ) {
            DiscoveryFeed(
                FeedStatus(state.isLoading, state.isLoadingMore, state.hasMore, state.repos.isEmpty(), state.errorMessage, state.isOffline),
                state.repos,
                state.isGridLayout,
                id = { it.repository.id },
                onRetry = { viewModel.onAction(FeedAction.OnRetry) },
                onLoadMore = { viewModel.onAction(FeedAction.OnLoadMore) },
                empty = { EmptyFeed(state) { viewModel.onAction(FeedAction.OnResetFilters) } },
            ) { _, card ->
                RepoCard(
                    card,
                    listDetail::show,
                    if (state.isGridLayout) CardFeed.Plain else CardFeed.Release,
                    compact = state.isGridLayout,
                    actions =
                        CardActions(
                            onShare = { viewModel.onAction(FeedAction.OnShareClick(card.repository)) },
                            onToggleSeen = {
                                viewModel.onAction(
                                    if (card.isSeen) FeedAction.OnMarkAsUnseen(card.repository.id) else FeedAction.OnMarkAsSeen(card.repository),
                                )
                            },
                            onHide = { viewModel.onAction(FeedAction.OnHideRepository(card.repository)) },
                        ),
                )
            }
        }
    }
}

@Composable
private fun EmptyFeed(
    state: FeedState,
    onReset: () -> Unit,
) {
    val platform = if (state.selectedPlatform == DiscoveryPlatform.All) stringResource(Texts.category_all) else state.selectedPlatform.label
    Notice(
        stringResource(Texts.feed_empty_title),
        stringResource(Texts.feed_empty_subtitle, stringResource(state.selectedCategory.label), platform),
    ) { KomiButton(onReset, stringResource(Texts.feed_empty_reset), variant = ButtonVariant.Outline) }
}
