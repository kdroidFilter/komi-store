package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.ColorInterpolationMethod
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.functions.colorMix
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Section
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.devprofile.domain.model.ContributionCalendar
import zed.rainxch.devprofile.presentation.firstWeekday
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic

private const val CELL = 11

val ContributionGridStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Grid)
                .gridTemplateRows { repeat(7) { size(CELL.px) } }
                .gridAutoColumns { size(CELL.px) }
                .gridAutoFlow(GridAutoFlow.Column)
                .gap(3.px)
                .padding { bottom(3.px) }
        }
        cssRule(" > *") { Modifier.borderRadius(2.px) }
    }

/** The colors of the five levels, from the least to the most contributions. */
private val LevelColors =
    listOf(Palette.SurfaceContainerHigh.value()) +
        listOf(25, 50, 75).map {
            colorMix(ColorInterpolationMethod.Srgb, Palette.Primary.value() to it.percent, Palette.SurfaceContainerHigh.value() to (100 - it).percent)
        } + Palette.Primary.value()

/** `ContributionCalendarCard`: a year of contributions, a square for a day and a column for a week. */
@Composable
fun ContributionCard(
    contributions: ContributionCalendar?,
    isLoading: Boolean,
) {
    val muted = Palette.OnSurfaceVariant.value()
    Section(surface().innerPadding(16, 16).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.SpaceBetween).margin(bottom = 12.px).toAttrs()) {
            KomiText(stringResource(Texts.dev_profile_contribution_activity), role = TextRole.SectionTitle, tag = "h2")
            contributions?.let { KomiText(stringResource(Texts.dev_profile_contributions_this_year, it.totalLastYear), role = TextRole.Mono, color = muted) }
        }
        if (contributions == null) {
            KomiText(stringResource(if (isLoading) Texts.loading else Texts.dev_profile_contributions_load_failed), color = muted)
            return@Section
        }
        if (contributions.days.isNotEmpty()) {
            Div(
                Modifier
                    .overflow { x(Overflow.Auto) }
                    .styleModifier { property("scrollbar-width", "none") } // no type for `scrollbar-width`
                    .toAttrs(),
            ) {
                Div(ContributionGridStyle.toModifier().ariaHidden().toAttrs()) {
                    val first = firstWeekday(contributions.days) + 1
                    contributions.days.forEachIndexed { index, day ->
                        Div(
                            Modifier
                                .thenIf(index == 0) { Modifier.gridRow(first) }
                                .backgroundColor(LevelColors[day.level.coerceIn(0, 4)])
                                .toAttrs(),
                        )
                    }
                }
            }
        }
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(4.px).margin(top = 8.px).ariaHidden().toAttrs()) {
            KomiText(stringResource(Texts.dev_profile_contributions_less), role = TextRole.Overline, color = muted)
            LevelColors.forEach { Div(LegendCellStyle.toModifier().backgroundColor(it).toAttrs()) }
            KomiText(stringResource(Texts.dev_profile_contributions_more), role = TextRole.Overline, color = muted)
        }
    }
}

val LegendCellStyle =
    CssStyle {
        base { Modifier.size(CELL.px) }
        classic { Modifier.borderRadius(50.percent) }
    }
