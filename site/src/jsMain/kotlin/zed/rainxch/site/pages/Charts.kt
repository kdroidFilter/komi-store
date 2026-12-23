package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.core.Page
import kotlinx.browser.window
import kotlinx.coroutines.flow.map
import org.w3c.dom.SMOOTH
import org.w3c.dom.ScrollBehavior
import org.w3c.dom.ScrollToOptions
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.home.presentation.HomeAction
import zed.rainxch.home.presentation.HomeEvent
import zed.rainxch.home.presentation.HomeViewModel
import zed.rainxch.home.presentation.model.ChartTab
import zed.rainxch.home.presentation.model.toDiscoveryUi
import zed.rainxch.site.components.CardActions
import zed.rainxch.site.components.CardFeed
import zed.rainxch.site.components.ChipRow
import zed.rainxch.site.components.DiscoveryFeed
import zed.rainxch.site.components.FeedBarActions
import zed.rainxch.site.components.FeedChip
import zed.rainxch.site.components.FeedStatus
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.ListDetail
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.RepoCard
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.rememberListDetail
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.WindowSize

/** The charts: `HomeRoot` in the app. */
@Page
@Composable
fun ChartsPage() {
    val viewModel = siteViewModel<HomeViewModel>()
    val state by viewModel.state.collectAsState()
    val listDetail = rememberListDetail()
    val desktop = WindowSize.isDesktop()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is HomeEvent.OnMessage -> Toasts.show(event.message)
            HomeEvent.OnScrollToListTop -> window.scrollTo(ScrollToOptions(top = 0.0, behavior = ScrollBehavior.SMOOTH))
        }
    }
    ListDetail(listDetail, narrow = true) {
        Screen(
            title = "${stringResource(Texts.bottom_nav_top_charts_title)} | Komi Store",
            topBar = {
                KomiTopBar(
                    title = stringResource(Texts.home_masthead_title),
                    titleAccent = stringResource(Texts.home_masthead_subtitle),
                    actions = if (desktop) null else ({ FeedBarActions(state.selectedPlatform) { viewModel.onAction(HomeAction.OnPlatformSelected(it)) } }),
                    below = {
                        ChipRow(
                            ChartTab.entries.map { chart ->
                                FeedChip(stringResource(chart.label), chart == state.selectedChart) { viewModel.onAction(HomeAction.OnChartSelected(chart)) }
                            },
                        )
                    },
                )
            },
        ) {
            DiscoveryFeed(
                FeedStatus(state.isLoading, state.isLoadingMore, state.hasMore, state.repos.isEmpty(), state.errorMessage),
                state.repos,
                state.isGridLayout,
                id = { it.id },
                onRetry = { viewModel.onAction(HomeAction.OnRetry) },
                onLoadMore = { viewModel.onAction(HomeAction.OnLoadMore) },
            ) { index, card ->
                RepoCard(
                    card.toDiscoveryUi(),
                    listDetail::show,
                    state.selectedChart.feed,
                    rank = if (state.selectedChart == ChartTab.Popular) index + 1 else 1,
                    compact = state.isGridLayout,
                    actions =
                        CardActions(
                            onShare = { viewModel.onAction(HomeAction.OnShareClick(card.rawRepository)) },
                            onToggleSeen = {
                                viewModel.onAction(if (card.isSeen) HomeAction.OnMarkAsUnseen(card.id) else HomeAction.OnMarkAsSeen(card.rawRepository))
                            },
                            onHide = { viewModel.onAction(HomeAction.OnHideRepository(card.rawRepository)) },
                        ),
                )
            }
        }
    }
}

private val ChartTab.label: TextKey
    get() =
        when (this) {
            ChartTab.Trending -> Texts.home_chart_trending
            ChartTab.Releases -> Texts.home_chart_releases
            ChartTab.Popular -> Texts.home_chart_popular
        }

private val ChartTab.feed: CardFeed
    get() =
        when (this) {
            ChartTab.Trending -> CardFeed.Trending
            ChartTab.Releases -> CardFeed.Release
            ChartTab.Popular -> CardFeed.Popular
        }
