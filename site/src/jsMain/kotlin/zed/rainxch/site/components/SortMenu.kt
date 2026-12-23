package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.map
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource

/** The order of a list, picked in its bar. */
@Composable
fun <T> SortMenu(
    options: List<T>,
    selected: T,
    label: (T) -> TextKey,
    onSelect: (T) -> Unit,
) {
    val entries = options.map { option -> MenuItem(stringResource(label(option)), selected = option == selected) { onSelect(option) } }
    Dropdown(entries, inBar = true) { open ->
        KomiIconButton(Icons.AutoMirrored.Rounded.Sort, stringResource(Texts.sort_label), open)
    }
}
