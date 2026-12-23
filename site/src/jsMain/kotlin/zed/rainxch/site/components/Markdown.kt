package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Text

/** Placeholder: the real component replaces this file at the merge. Shows the source as text. */
@Composable
fun Markdown(
    content: String,
    modifier: Modifier = Modifier,
    onLink: ((String) -> Boolean)? = null,
) {
    Div(modifier.whiteSpace(WhiteSpace.PreWrap).overflowWrap(OverflowWrap.Anywhere).toAttrs()) { Text(content) }
}
