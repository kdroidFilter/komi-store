package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.manga

/** The height of a compact bar with its line. */
private const val MANGA_BAR = 57

/** The bar of a screen without actions, whose title is not compact. */
private const val MANGA_LARGE_BAR = 65
private const val CLASSIC_BAR = 64

val UnderBarStyle =
    CssStyle {
        base { Modifier.position(Position.Sticky).top(CLASSIC_BAR.px).zIndex(9).backgroundColor(Palette.Background.value()) }
        manga {
            // Its paper goes on with the squares of the page's
            Modifier.top(MANGA_BAR.px).styleModifier { property("background-position", "-1px ${-1 - MANGA_BAR}px") }
        }
    }

/** What stays under the compact bar of a screen while its list scrolls: a search, filters. */
@Composable
fun UnderBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Div(GridPaperStyle.toModifier().then(UnderBarStyle.toModifier()).then(modifier).toAttrs()) { content() }
}

/** The height a screen has under its compact bar, for what stands in its middle. */
val UnderBarHeightStyle =
    CssStyle {
        base { Modifier.minHeight(100.vh - CLASSIC_BAR.px) }
        manga { Modifier.minHeight(100.vh - MANGA_BAR.px) }
        manga(".large-bar") { Modifier.minHeight(100.vh - MANGA_LARGE_BAR.px) }
    }
