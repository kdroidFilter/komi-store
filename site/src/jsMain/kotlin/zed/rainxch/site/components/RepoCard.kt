package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Visibility
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.TagElement
import org.w3c.dom.HTMLElement
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.presentation.model.DiscoveryRepositoryUi
import zed.rainxch.core.presentation.model.GithubRepoSummaryUi
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.compactCount
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.core.presentation.utils.releasedAgo
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded

/** What the badge of a card says: `KomiRepoCardFeed` in the app. */
enum class CardFeed { Plain, Popular, Trending, Release }

/** What can be done to a repository from its card. */
class CardActions(
    val onShare: () -> Unit,
    val onToggleSeen: (() -> Unit)? = null,
    val onHide: (() -> Unit)? = null,
)

@CssLayer("component-styles")
val RepoCardStyle =
    CssStyle {
        base { Modifier.innerPadding(15, 15) }
        cssRule(".compact") { Modifier.innerPadding(13, 13) }
        cssRule(" .card-link::after") { Modifier.content("").cover((-3).px).zIndex(1) }
        // Takes no room: the app has a long press instead
        cssRule(" .card-more") {
            Modifier.position(Position.Absolute).right(0.px).top((-12).px).zIndex(2).opacity(0).backgroundColor(Palette.Surface.value())
        }
        classic(" .card-more") { Modifier.backgroundColor(Palette.SurfaceContainer.value()) }
        cssRule(":is(:hover, :focus-within) .card-more") { Modifier.opacity(1) }
    }

/** `KomiRepoCard`: the whole card is the link of the repository; its other actions are in a sheet. */
@Composable
fun RepoCard(
    card: DiscoveryRepositoryUi,
    onOpen: ((GithubRepoSummaryUi) -> Unit)?,
    feed: CardFeed = CardFeed.Plain,
    rank: Int = 1,
    compact: Boolean = false,
    actions: CardActions? = null,
) {
    val repo = card.repository
    val gap = if (compact) 9.px else 11.px
    var showActions by remember { mutableStateOf(false) }

    Article(
        surface(screentone = true)
            .then(RepoCardStyle.toModifier())
            .then(pressable())
            .thenIf(compact) { Modifier.classNames("compact") }
            .toAttrs {
                // A long press on a touch screen; the right click of a mouse keeps the browser's menu
                onContextMenu { event ->
                    if (actions != null && event.nativeEvent.asDynamic().pointerType == "touch") {
                        event.preventDefault()
                        showActions = true
                    }
                }
            },
    ) {
        Div(Modifier.position(Position.Relative).display(DisplayStyle.Flex).alignItems(AlignItems.FlexStart).gap(12.px).toAttrs { classes("card-head") }) {
            Avatar(repo.owner.avatarUrl, repo.name, if (compact) 40 else 60)
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                RepoTitle(repo, onOpen)
                RepoOwner(repo, compact)
                repo.ratingAverage?.takeIf { repo.ratingCount > 0 }?.let {
                    CompactRating(it, repo.ratingCount, Modifier.margin(top = 4.px))
                }
            }
            if (!compact) CardBadge(repo, feed, rank)
        }
        KomiText(repo.description.orEmpty(), Modifier.margin(top = gap), maxLines = 2, tag = "p")

        val platforms = repo.availablePlatforms.filter { it != DiscoveryPlatform.All }
        if (compact && (platforms.isNotEmpty() || feed != CardFeed.Plain)) {
            Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(6.px).margin(top = gap).toAttrs()) {
                platforms.forEach { platform ->
                    platform.icon?.let { KomiIcon(it, Modifier.color(Palette.OnSurfaceVariant.value()), 16.px, platform.label) }
                }
                Div(Modifier.flexGrow(1).toAttrs())
                CardBadge(repo, feed, rank)
            }
        } else if (platforms.isNotEmpty()) {
            Div(Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).gap(7.px).margin(top = gap).toAttrs()) {
                platforms.forEach { KomiChip(it.label, icon = it.icon) }
            }
        }
        Divider(modifier = Modifier.margin(top = if (compact) 9.px else 12.px))
        CardStats(repo, compact, onMore = { showActions = true }.takeIf { actions != null })
    }
    if (showActions && actions != null) RepoActionsSheet(repo, card.isSeen, actions) { showActions = false }
}

@Composable
private fun RepoTitle(
    repo: GithubRepoSummaryUi,
    onOpen: ((GithubRepoSummaryUi) -> Unit)?,
) {
    val panes = WindowSize.hasPanes()
    val href = SiteRoutes.repo(repo.owner.login, repo.name, repo.sourceHost)
    val link = Modifier.classNames("card-link")
    TagElement<HTMLElement>("h3", Modifier.toAttrs()) {
        val title = @Composable { KomiText(repo.name, role = TextRole.CardTitle, maxLines = 1, ellipsis = true, tag = "span") }
        // Beside its list when the window has room, else on a page of its own
        if (panes && onOpen != null) ActionLink(href, { onOpen(repo) }, link) { title() } else SiteLink(href, link) { title() }
    }
}

@Composable
private fun RepoOwner(
    repo: GithubRepoSummaryUi,
    compact: Boolean,
) {
    val color = Palette.OnSurfaceVariant.value()
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(7.px).margin(top = 5.px).toAttrs()) {
        KomiText("@${repo.owner.login}", role = TextRole.Caption, color = color, maxLines = 1, ellipsis = true)
        if (!compact) {
            Div(Modifier.size(4.px).flexShrink(0).rotate(45.deg).backgroundColor(color).toAttrs())
            KomiText(repo.language.orEmpty(), Modifier.flexShrink(0), TextRole.Caption, color, maxLines = 1)
        }
    }
}

@Composable
private fun CardStats(
    repo: GithubRepoSummaryUi,
    compact: Boolean,
    onMore: (() -> Unit)?,
) {
    Div(
        Modifier
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(if (compact) 8.px else 13.px)
            .margin(top = if (compact) 9.px else 11.px)
            .toAttrs(),
    ) {
        Stat(Icons.Filled.Star, compactCount(repo.stargazersCount), Palette.Primary.value())
        Stat(Icons.Outlined.Download, compactCount(repo.downloadCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()))
        if (!compact) releasedAgo(repo.latestReleaseDate)?.let { Stat(Icons.Outlined.Schedule, stringResource(it)) }
        Div(Modifier.position(Position.Relative).flexGrow(1).height(0.px).toAttrs()) {
            onMore?.let {
                PlainButton(it, Modifier.classNames("card-more").ariaLabel(stringResource(Texts.cd_more_actions))) {
                    KomiIcon(Icons.Filled.MoreVert, size = 24.px)
                }
            }
        }
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(2.px).flexShrink(0).toAttrs()) {
            if (!compact) KomiText("Read", role = TextRole.LabelSmall, maxLines = 1)
            KomiIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, size = 16.px)
        }
    }
}

@Composable
private fun Stat(
    icon: IconData,
    value: String,
    iconColor: CSSColorValue = Palette.OnSurface.value(),
) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(5.px).flexShrink(0).toAttrs()) {
        KomiIcon(icon, Modifier.color(iconColor), 15.px)
        KomiText(value, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1)
    }
}

@Composable
private fun RepoActionsSheet(
    repo: GithubRepoSummaryUi,
    isSeen: Boolean,
    actions: CardActions,
    onDismiss: () -> Unit,
) {
    KomiSheet(onDismiss, SheetPlacement.Bottom, title = repo.fullName) { close ->
        fun closing(action: () -> Unit) = {
            close()
            action()
        }
        ActionRow(Icons.Filled.Share, stringResource(Texts.share_repository), closing(actions.onShare))
        ExternalLink(repo.htmlUrl, ActionRowStyle.toModifier()) {
            KomiIcon(Icons.Filled.OpenInBrowser, size = 22.px)
            KomiText(stringResource(Texts.open_on_github))
        }
        actions.onToggleSeen?.let {
            val label = if (isSeen) Texts.mark_as_unviewed else Texts.mark_as_viewed
            ActionRow(Icons.Outlined.Visibility, stringResource(label), closing(it))
        }
        actions.onHide?.let {
            ActionRow(Icons.Filled.VisibilityOff, stringResource(Texts.hide_repository), closing(it), Modifier.color(Palette.Error.value()))
        }
    }
}

@CssLayer("component-styles")
val ActionRowStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(14.px)
                .width(100.percent)
                .padding(topBottom = 14.px, leftRight = 8.px)
        }
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), ":hover") { Modifier.backgroundColor(Palette.OnSurface.value().faded(8)) }
    }

@Composable
private fun ActionRow(
    icon: IconData,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlainButton(onClick, ActionRowStyle.toModifier().then(modifier)) {
        KomiIcon(icon, size = 22.px)
        KomiText(label)
    }
}
