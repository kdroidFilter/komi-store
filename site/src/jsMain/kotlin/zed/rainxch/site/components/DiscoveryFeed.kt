package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import com.varabyte.kobweb.browser.dom.observers.IntersectionObserver
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga

data class FeedChip(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
)

/** Where a feed stands: `DiscoveryFeedStatus` in the app. */
data class FeedStatus(
    val isLoading: Boolean,
    val isLoadingMore: Boolean,
    val hasMore: Boolean,
    val isEmpty: Boolean,
    val error: String?,
    val isOffline: Boolean = false,
)

val ChipRowStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .gap(8.px)
                .padding(topBottom = 6.px, leftRight = 12.px)
                .overflow { x(Overflow.Auto) }
                .backgroundColor(Palette.Background.value())
                .styleModifier { property("scrollbar-width", "none") } // no type for `scrollbar-width`
        }
        manga { Modifier.borderTop(3.px, LineStyle.Solid, Palette.Outline.value()) }
    }

/** The filters of a feed, under the bar of its screen. */
@Composable
fun ChipRow(chips: List<FeedChip>) {
    if (chips.isEmpty()) return
    Div(ChipRowStyle.toModifier().toAttrs()) {
        chips.forEachIndexed { index, chip ->
            KomiChip(chip.label, kind = ChipKind.Filter, selected = chip.selected, index = index, onClick = chip.onClick)
        }
    }
}

/** Explore and the charts: the cards, and what stands in their place before them or without them. */
@Composable
fun <T> DiscoveryFeed(
    status: FeedStatus,
    items: List<T>,
    gridLayout: Boolean,
    id: (T) -> Any,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    empty: @Composable () -> Unit = { Notice(stringResource(Texts.feed_empty_title), padding = 96) },
    card: @Composable (index: Int, item: T) -> Unit,
) {
    Div(Modifier.position(Position.Relative).padding(leftRight = 12.px, bottom = 32.px).toAttrs()) {
        when {
            status.isLoading && status.isEmpty -> Loading(stringResource(Texts.feed_loading))

            status.error != null && status.isEmpty ->
                Notice(stringResource(Texts.feed_failed_to_load), status.error, padding = 96) {
                    KomiButton(onRetry, stringResource(Texts.home_retry), variant = ButtonVariant.Outline)
                }

            else -> {
                if (status.isOffline) {
                    KomiText(
                        stringResource(Texts.feed_offline),
                        Modifier.padding(top = 2.px, bottom = 12.px),
                        TextRole.Overline,
                        Palette.OnSurfaceVariant.value(),
                    )
                }
                if (status.isEmpty) {
                    empty()
                } else {
                    StaggeredGrid(items, if (gridLayout) 260 else 550, id, card)
                    FeedEnd(status, items.size, onLoadMore)
                }
            }
        }
    }
}

@Composable
private fun FeedEnd(
    status: FeedStatus,
    count: Int,
    onLoadMore: () -> Unit,
) {
    if (status.hasMore && !status.isLoadingMore) LoadMoreMarker(count, onLoadMore)
    if (status.isLoadingMore) {
        CircularProgress(28.px, Modifier.margin(topBottom = 16.px, leftRight = autoLength))
    } else if (!status.hasMore) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).padding(topBottom = 18.px).toAttrs()) {
            Divider(modifier = Modifier.flexGrow(1))
            if (isManga()) KomiText(stringResource(Texts.feed_end_cap), role = TextRole.Overline, color = Palette.OnSurfaceVariant.value())
            Divider(modifier = Modifier.flexGrow(1))
        }
    }
}

/** Asks for the next page when the end of the list comes within a screen. */
@Composable
private fun LoadMoreMarker(
    count: Int,
    onLoadMore: () -> Unit,
) {
    val current by rememberUpdatedState(onLoadMore)
    key(count) {
        Div(
            Modifier.toAttrs {
                ref { marker ->
                    val observer =
                        IntersectionObserver(IntersectionObserver.Options(rootMargin = "800px")) { entries ->
                            if (entries.any { it.isIntersecting }) current()
                        }
                    observer.observe(marker)
                    onDispose { observer.disconnect() }
                }
            },
        )
    }
}

@Composable
fun Loading(
    text: String? = null,
    padding: Int = 96,
) {
    Div(CenteredStyle.toModifier().gap(12.px).padding(topBottom = padding.px).toAttrs()) {
        LoadingIndicator()
        text?.let { KomiText(it, color = Palette.OnSurfaceVariant.value()) }
    }
}

val CenteredStyle =
    CssStyle.base {
        Modifier
            .position(Position.Relative)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .justifyContent(JustifyContent.Center)
            .textAlign(TextAlign.Center)
    }

/** A screen, or a part of one, that has only something to say. */
@Composable
fun Notice(
    title: String,
    text: String? = null,
    padding: Int = 64,
    action: (@Composable () -> Unit)? = null,
) {
    Div(CenteredStyle.toModifier().gap(16.px).padding(topBottom = padding.px, leftRight = 32.px).toAttrs()) {
        KomiText(title, role = TextRole.SectionTitle, tag = "h2")
        text?.let { KomiText(it, color = Palette.OnSurfaceVariant.value(), tag = "p") }
        action?.invoke()
    }
}
