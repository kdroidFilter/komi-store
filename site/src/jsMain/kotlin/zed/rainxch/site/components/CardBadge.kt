package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.model.GithubRepoSummaryUi
import zed.rainxch.core.presentation.utils.compactCount
import zed.rainxch.core.presentation.utils.daysSinceIso
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.isManga

@Composable
fun CardBadge(
    repo: GithubRepoSummaryUi,
    feed: CardFeed,
    rank: Int,
) {
    val isNew = (daysSinceIso(repo.latestReleaseDate) ?: Int.MAX_VALUE) <= 7
    val dailyStars = repo.dailyStars ?: 0
    val shown =
        when (feed) {
            CardFeed.Plain -> false
            CardFeed.Popular -> true
            CardFeed.Trending -> dailyStars > 0
            CardFeed.Release -> isNew
        }
    if (!shown) return
    when {
        !isManga() -> ClassicBadge(feed, rank, dailyStars)
        feed == CardFeed.Popular -> RankStamp(rank)
        feed == CardFeed.Trending -> BurstBadge("+${compactCount(dailyStars)}")
        else -> NewReleaseStamp(repo.latestReleaseTag)
    }
}

@Composable
private fun RankStamp(rank: Int) {
    val centered = Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
    Div(
        centered
            .position(Position.Relative)
            .size(52.px)
            .flexShrink(0)
            .rotate((-8).deg)
            .borderRadius(50.percent)
            .border(stroke(2.5), LineStyle.Solid, Palette.Outline.value())
            .backgroundColor(Palette.Primary.value())
            .color(Palette.OnPrimary.value())
            .toAttrs(),
    ) {
        Div(Modifier.cover(0.5.px).borderRadius(50.percent).border(stroke(1.5), LineStyle.Solid, Palette.OnPrimary.value().faded(55)).toAttrs())
        KomiText("NO.", role = TextRole.Overline)
        KomiText(rank.toString().padStart(2, '0'), role = TextRole.Numeral)
    }
}

/** `StarburstShape`: 12 spikes, whose hollows are at two thirds of the radius. */
private val Starburst =
    (0 until 24).joinToString(" ") { point ->
        val radius = if (point % 2 == 0) 29.0 else 29 * 0.66
        val angle = PI * point / 12 - PI / 2
        "${29 + radius * cos(angle)},${29 + radius * sin(angle)}"
    }

@Composable
private fun BurstBadge(text: String) {
    Div(Modifier.position(Position.Relative).display(DisplayStyle.Grid).placeItems(AlignItems.Center, JustifyItems.Center).size(58.px).flexShrink(0).toAttrs()) {
        Div(
            Modifier.cover().ariaHidden().toAttrs {
                ref { element ->
                    element.innerHTML = """<svg viewBox="0 0 58 58" width="58" height="58" style="display:block"><clipPath id="burst"><polygon points="$Starburst"/></clipPath>""" +
                        """<polygon points="$Starburst" clip-path="url(#burst)" fill="${Palette.Primary.value()}" stroke="${Palette.Outline.value()}" stroke-width="4"/></svg>"""
                    onDispose { }
                }
            },
        )
        KomiText(text, Modifier.position(Position.Relative).rotate((-6).deg), TextRole.Stamp, Palette.OnPrimary.value(), maxLines = 1)
    }
}

@Composable
private fun NewReleaseStamp(version: String?) {
    Div(
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.FlexEnd)
            .gap(4.px)
            .flexShrink(0)
            .toAttrs(),
    ) {
        Div(
            Modifier
                .rotate(2.deg)
                .padding(topBottom = 1.px, leftRight = 5.px)
                .border(2.px, LineStyle.Solid, Palette.Outline.value())
                .backgroundColor(Palette.Primary.value())
                .toAttrs(),
        ) { KomiText("New Release", role = TextRole.Overline, color = Palette.OnPrimary.value(), maxLines = 1) }
        version?.let { KomiText("v$it", role = TextRole.Mono, maxLines = 1) }
    }
}

@Composable
private fun ClassicBadge(
    feed: CardFeed,
    rank: Int,
    dailyStars: Int,
) {
    val text =
        when (feed) {
            CardFeed.Popular -> "No. $rank"
            CardFeed.Trending -> "+${compactCount(dailyStars)}"
            else -> "New"
        }
    Div(Modifier.padding(topBottom = 4.px, leftRight = 8.px).borderRadius(8.px).backgroundColor(Palette.PrimaryContainer.value()).flexShrink(0).toAttrs()) {
        KomiText(text, role = TextRole.LabelSmall, color = Palette.OnPrimaryContainer.value(), maxLines = 1)
    }
}
