package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.home.domain.model.HomeCategory
import zed.rainxch.home.presentation.categorylist.CategoryListAction
import zed.rainxch.home.presentation.categorylist.CategoryListViewModel
import zed.rainxch.home.presentation.categorylist.titleText
import zed.rainxch.home.presentation.model.toDiscoveryUi
import zed.rainxch.site.components.CardFeed
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LoadMoreMarker
import zed.rainxch.site.components.LoadingIndicator
import zed.rainxch.site.components.RepoCard
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.StaggeredGrid
import zed.rainxch.site.components.UnderBarHeightStyle
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource

/** A chart of its own: `CategoryListRoot` in the app. */
@Page("/category/{name}")
@Composable
fun CategoryPage() {
    val name = rememberPageContext().route.params.getValue("name")
    val category = HomeCategory.entries.find { it.name.equals(name, ignoreCase = true) } ?: HomeCategory.HOT_RELEASE
    val viewModel = siteViewModel<CategoryListViewModel>(LocalPageEntry.current, category)
    val state by viewModel.state.collectAsState()
    val title = stringResource(category.titleText)

    Screen(
        title = "$title | Komi Store",
        topBar = { KomiTopBar(title, compact = true, backTo = SiteRoutes.CHARTS) },
    ) {
        if (state.isLoading && state.cards.isEmpty()) {
            Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).toAttrs()) { LoadingIndicator() }
            return@Screen
        }
        Div(Modifier.position(Position.Relative).padding(12.px).toAttrs()) {
            StaggeredGrid(state.cards, if (state.isGridLayout) 260 else 550, { it.id }) { index, card ->
                RepoCard(
                    card.toDiscoveryUi(),
                    onOpen = null,
                    feed = if (category == HomeCategory.MOST_POPULAR) CardFeed.Popular else CardFeed.Plain,
                    rank = index + 1,
                    compact = state.isGridLayout,
                )
            }
            if (state.hasMorePages && !state.isLoadingMore) LoadMoreMarker(state.cards.size) { viewModel.onAction(CategoryListAction.OnLoadMore) }
            if (state.isLoadingMore) CircularProgress(24.px, Modifier.margin(topBottom = 12.px, leftRight = autoLength))
        }
    }
}
