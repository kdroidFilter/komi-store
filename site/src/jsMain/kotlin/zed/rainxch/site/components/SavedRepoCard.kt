package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H3
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

class CardFact(
    val icon: IconData,
    val label: String,
    val color: CSSColorValue = Palette.OnSurfaceVariant.value(),
)

/** The grid of the lists the visitor makes: `StaggeredGridCells.Adaptive(350.dp)`. */
@Composable
fun <T> SavedRepoGrid(
    items: List<T>,
    id: (T) -> Any,
    card: @Composable (T) -> Unit,
) {
    Div(Modifier.position(Position.Relative).padding(topBottom = 12.px, leftRight = 8.px).toAttrs()) {
        StaggeredGrid(items, id = id, minCardWidth = 350, spacing = 12) { _, item -> card(item) }
    }
}

/** The search over a list of repositories. */
@Composable
fun RepoSearch(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    UnderBar(Modifier.padding(topBottom = 8.px, leftRight = 12.px)) {
        KomiTextField(
            query,
            onQueryChange,
            placeholder = stringResource(Texts.search_repositories_hint),
            leadingIcon = Icons.Rounded.Search,
            onClear = { onQueryChange("") },
        )
    }
}

/** A repository of the favourites or of the history: its owner over it, its [facts] under it. */
@Composable
fun SavedRepoCard(
    owner: String,
    ownerAvatarUrl: String,
    name: String,
    description: String?,
    href: String,
    facts: List<CardFact>,
    isOwn: Boolean = false,
    action: @Composable (Modifier) -> Unit,
) {
    Article(surface().then(pressable()).innerPadding(16, 16).toAttrs()) {
        SiteLink(
            SiteRoutes.developer(owner),
            OverCoverLink.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).padding(topBottom = 2.px),
        ) {
            Picture(ownerAvatarUrl, 28)
            KomiText(owner, role = TextRole.LabelSmall, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true)
            if (isOwn) KomiIcon(Icons.Filled.Verified, Modifier.color(Palette.Primary.value()), 16.px, stringResource(Texts.self_owned_badge))
        }
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.FlexStart).gap(12.px).margin(top = 8.px).toAttrs()) {
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                H3 {
                    SiteLink(href, CoverLinkStyle.toModifier()) { KomiText(name, role = TextRole.CardTitle, maxLines = 1, ellipsis = true, tag = "span") }
                }
                description?.let {
                    KomiText(it, Modifier.margin(top = 4.px), color = Palette.OnSurfaceVariant.value(), maxLines = 2, ellipsis = true, tag = "p")
                }
            }
            action(OverCoverLink)
        }
        FactChips(facts, Modifier.margin(top = 12.px))
    }
}

@Composable
fun FactChips(
    facts: List<CardFact>,
    modifier: Modifier = Modifier,
    more: @Composable () -> Unit = {},
) {
    Div(Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).alignItems(AlignItems.FlexStart).gap(8.px).then(modifier).toAttrs()) {
        facts.forEach { KomiChip(it.label, small = true, icon = it.icon, iconSize = 12, iconColor = it.color) }
        more()
    }
}
