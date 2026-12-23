package zed.rainxch.site.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.style.StyleScope
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.css.CSSMediaQuery
import org.w3c.dom.events.Event

/** The site is the Android app on a narrow window, and the desktop app from [DESKTOP]. */
object WindowSize {
    private const val DESKTOP = "(min-width: 600.02px)"
    const val PHONE = "not (min-width: 600.02px)"

    /** The sidebar opens. */
    private const val WIDE = "(min-width: 1140px)"

    /** `AdaptiveListDetailScaffold`: room for a list of 480 px and a detail of 600 beside the sidebar. */
    private const val PANES = "(min-width: 1296px)"

    val Desktop = CSSMediaQuery.Raw(DESKTOP)
    val Wide = CSSMediaQuery.Raw(WIDE)
    val Panes = CSSMediaQuery.Raw(PANES)

    @Composable
    fun isDesktop(): Boolean = rememberMediaQuery(DESKTOP).value

    @Composable
    fun hasPanes(): Boolean = rememberMediaQuery(PANES).value
}

fun StyleScope.desktop(createModifier: () -> Modifier) = cssRule(WindowSize.Desktop, createModifier)

fun StyleScope.wide(createModifier: () -> Modifier) = cssRule(WindowSize.Wide, createModifier)

@Composable
fun rememberMediaQuery(query: String): State<Boolean> {
    val list = remember(query) { window.matchMedia(query) }
    val matches = remember(list) { mutableStateOf(list.matches) }
    DisposableEffect(list) {
        val listener: (Event) -> Unit = { matches.value = list.matches }
        list.addEventListener("change", listener)
        onDispose { list.removeEventListener("change", listener) }
    }
    return matches
}
