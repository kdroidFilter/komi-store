package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.search.presentation.SearchAction
import zed.rainxch.search.presentation.SearchState
import zed.rainxch.search.presentation.model.ProgrammingLanguageUi
import zed.rainxch.search.presentation.model.SortByUi
import zed.rainxch.search.presentation.model.SortOrderUi
import zed.rainxch.search.presentation.utils.label as name
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.ChipKind
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiChip
import zed.rainxch.site.components.KomiDialog
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.PillButton
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.SheetPlacement
import zed.rainxch.site.components.ariaPressed
import zed.rainxch.site.components.icon
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic

/** The filters, and what they open: the languages and the order. */
@Composable
fun SearchSheets(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
) {
    if (state.isFiltersSheetVisible) FiltersSheet(state, onAction)
    if (state.isLanguageSheetVisible) {
        KomiSheet({ onAction(SearchAction.OnToggleLanguageSheetVisibility) }, SheetPlacement.Bottom, stringResource(Texts.filter_by_language)) { close ->
            Div(
                Modifier
                    .display(DisplayStyle.Grid)
                    .gridTemplateColumns { repeat(2) { minmax(0.px, 1.fr) } }
                    .columnGap(8.px)
                    .rowGap(8.px)
                    .padding(leftRight = 16.px, bottom = 32.px)
                    .maxHeight(420.px)
                    .overflow { y(Overflow.Auto) }
                    .toAttrs(),
            ) {
                ProgrammingLanguageUi.entries.forEach { language ->
                    KomiChip(stringResource(language.name()), kind = ChipKind.Filter, selected = language == state.selectedLanguage, onClick = {
                        onAction(SearchAction.OnLanguageSelected(language))
                        close()
                    })
                }
            }
        }
    }
    if (state.isSortByDialogVisible) SortDialog(state, onAction)
}

@Composable
private fun FiltersSheet(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
) {
    KomiSheet({ onAction(SearchAction.OnToggleFiltersSheet) }, SheetPlacement.Bottom) { close ->
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(20.px).padding(topBottom = 8.px, leftRight = 20.px).toAttrs()) {
            Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).toAttrs()) {
                KomiText(stringResource(Texts.search_filters_title), Modifier.flex(1, 1, 0.px), TextRole.CardTitle, tag = "h2")
                KomiButton(
                    {
                        onAction(SearchAction.OnLanguageSelected(ProgrammingLanguageUi.All))
                        onAction(SearchAction.OnPlatformTypeSelected(DiscoveryPlatform.All))
                        onAction(SearchAction.OnSortBySelected(SortByUi.BestMatch))
                    },
                    stringResource(Texts.search_filters_reset),
                    variant = ButtonVariant.Text,
                    size = ButtonSize.Sm,
                )
            }
            FilterSection(Texts.search_filters_section_source) {
                PillGroup(state.availableSources, state.selectedSource, { it.label }) { onAction(SearchAction.OnSourceSelected(it)) }
            }
            FilterSection(Texts.search_filters_section_platform) {
                PillGroup(
                    DiscoveryPlatform.entries,
                    state.selectedSearchPlatform,
                    { if (it == DiscoveryPlatform.All) stringResource(Texts.category_all) else it.label },
                ) { onAction(SearchAction.OnPlatformTypeSelected(it)) }
            }
            FilterSection(Texts.search_filters_section_language) {
                PickerRow(Icons.Outlined.Language, stringResource(state.selectedLanguage.name())) {
                    onAction(SearchAction.OnToggleFiltersSheet)
                    onAction(SearchAction.OnToggleLanguageSheetVisibility)
                }
            }
            FilterSection(Texts.search_filters_section_sort) {
                PickerRow(Icons.AutoMirrored.Filled.Sort, stringResource(state.selectedSortBy.name())) {
                    onAction(SearchAction.OnToggleFiltersSheet)
                    onAction(SearchAction.OnToggleSortByDialogVisibility)
                }
            }
            KomiButton(close, stringResource(Texts.search_filters_apply), Modifier.margin(top = 24.px, bottom = 28.px), size = ButtonSize.Lg, fullWidth = true)
        }
    }
}

@Composable
private fun FilterSection(
    title: TextKey,
    content: @Composable () -> Unit,
) {
    Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(10.px).toAttrs()) {
        KomiText(stringResource(title), role = TextRole.Label, color = Palette.OnSurfaceVariant.value(), tag = "h3")
        content()
    }
}

/** One of [options], checked. */
@Composable
private fun <T> PillGroup(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Div(Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).gap(8.px).toAttrs()) {
        options.forEach { option ->
            val on = option == selected
            PillButton(label(option), { onSelect(option) }, Modifier.ariaPressed(on), on, solid = true, icon = Icons.Filled.Check.takeIf { on })
        }
    }
}

val PickerRowStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .width(100.percent)
                .padding(13.px)
                .border(1.px, LineStyle.Solid, Palette.Divider.value())
                .color(Palette.OnSurfaceVariant.value())
        }
        classic { Modifier.borderRadius(16.px) }
    }

@Composable
private fun PickerRow(
    icon: IconData,
    value: String,
    onClick: () -> Unit,
) {
    PlainButton(onClick, PickerRowStyle.toModifier().then(RippleStyle.toModifier())) {
        KomiIcon(icon, size = 18.px)
        KomiText(value, Modifier.flex(1, 1, 0.px).margin(left = 12.px), TextRole.Label, Palette.OnSurface.value(), tag = "span")
        KomiIcon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, size = 18.px)
    }
}

@Composable
private fun SortDialog(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
) {
    KomiDialog(
        { onAction(SearchAction.OnToggleSortByDialogVisibility) },
        stringResource(Texts.sort_by),
        buttons = { close -> KomiButton(close, stringResource(Texts.close), variant = ButtonVariant.Text, size = ButtonSize.Sm) },
    ) {
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(6.px).toAttrs()) {
            SortByUi.entries.forEach { sort ->
                KomiButton(
                    { onAction(SearchAction.OnSortBySelected(sort)) },
                    stringResource(sort.name()),
                    Modifier.ariaPressed(sort == state.selectedSortBy),
                    ButtonVariant.Text,
                    ButtonSize.Sm,
                    fullWidth = true,
                    leadingIcon = Icons.Filled.Check.takeIf { sort == state.selectedSortBy },
                )
            }
            Divider()
            Div(Modifier.display(DisplayStyle.Flex).gap(8.px).margin(top = 10.px).toAttrs()) {
                SortOrderUi.entries.forEach { order ->
                    KomiChip(stringResource(order.name()), kind = ChipKind.Filter, selected = order == state.selectedSortOrder, onClick = {
                        onAction(SearchAction.OnSortOrderSelected(order))
                    })
                }
            }
        }
    }
}
