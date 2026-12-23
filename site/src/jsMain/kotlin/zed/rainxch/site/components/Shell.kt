package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.Isolation
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.core.layout.Layout
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.navigation.remove
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.focus
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.js.json
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.attributes.rows
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Main
import org.w3c.dom.HTMLElement
import zed.rainxch.profile.presentation.announcements.AnnouncementsViewModel
import zed.rainxch.site.navigation.Destination
import zed.rainxch.site.navigation.LocalAppStoreOwner
import zed.rainxch.site.navigation.PageEntryScope
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.desktop
import zed.rainxch.site.theme.isManga

val ShellStyle =
    CssStyle {
        base { Modifier.minHeight(100.vh) }
        desktop { Modifier.display(DisplayStyle.Flex) }
    }

val PageAreaStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).isolation(Isolation.Isolate).minWidth(0.px).styleModifier { property("overflow-x", "clip") }.flexGrow(1).minHeight(100.vh) }
        cssRule(CSSMediaQuery.Raw(WindowSize.PHONE), ".tab") { Modifier.padding(bottom = BottomBarHeight) }
        cssRule(CSSMediaQuery.Raw(WindowSize.PHONE), ":is([data-personality=classic] *).tab") { Modifier.padding(bottom = 80.px) }
    }

val BottomBarHeight = 66.px

/** The navigation of every page, and what lasts from one page to the next. */
@Layout
@Composable
fun PageLayout(
    ctx: PageContext,
    content: @Composable () -> Unit,
) {
    val path = BasePath.remove(ctx.route.path)
    val section = Destination.of(path)
    // On a phone, Search is a screen over the tabs
    val tab = section?.takeUnless { it == Destination.Search }
    val announcements = siteViewModel<AnnouncementsViewModel>(LocalAppStoreOwner.current)
    val unread by announcements.unreadCount.collectAsState()

    remember { installRipples() }
    InkFilters()
    Div(ShellStyle.toModifier().toAttrs()) {
        if (SiteRoutes.hasSidebar(path)) Sidebar(path, unread)
        Div(PageAreaStyle.toModifier().thenIf(tab != null) { Modifier.classNames("tab") }.toAttrs()) {
            FocusedMain(path, fullHeight = tab == null) { PageEntryScope(content) }
        }
        if (tab != null) {
            if (isManga()) BottomBar(tab, unread) else TabCard(tab, unread)
        }
    }
    ToastHost(aboveBar = tab != null)
}

/** The content of the page: it takes the focus when the page changes, since the link that was pressed is gone. */
@Composable
private fun FocusedMain(
    path: String,
    fullHeight: Boolean,
    content: @Composable () -> Unit,
) {
    var main by remember { mutableStateOf<HTMLElement?>(null) }
    var shownPath by remember { mutableStateOf(path) }
    // Not a LaunchedEffect: it comes a frame later, and the page would show whole before it enters
    DisposableEffect(path) {
        if (shownPath != path) {
            main?.asDynamic()?.focus(json("preventScroll" to true))
            main?.enterFrom(Destination.of(shownPath), Destination.of(path))
        }
        shownPath = path
        onDispose { }
    }
    Main(
        Modifier
            .tabIndex(-1)
            .outline(0.px, LineStyle.None, Colors.Transparent)
            // What hangs from the bottom of the page needs it whole
            .thenIf(fullHeight) { Modifier.minHeight(100.vh) }
            .toAttrs {
                ref {
                    main = it
                    onDispose { }
                }
            },
    ) { content() }
}

/** The enter transition of the app's `NavHost`: from the side of its tab, or from the right. The page it replaces is gone. */
private fun HTMLElement.enterFrom(
    from: Destination?,
    to: Destination?,
) {
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return
    val side = if (from != null && to != null && to < from) -1 else 1
    asDynamic().animate(
        arrayOf(json("opacity" to 0, "translate" to "calc(100% / 6 * $side)"), json()),
        // While the page is long to draw, the animation waits for its time: it must hide the page already
        json("fill" to "backwards", "duration" to 300, "easing" to "cubic-bezier(0.4, 0, 0.2, 1)"),
    )
}

/** The filters that ink the avatars of the Manga look: `inkAvatarFilter`, by day and by night. */
@Composable
private fun InkFilters() {
    Div(
        Modifier.ariaHidden().position(Position.Absolute).size(0.px).toAttrs {
            ref { element ->
                element.innerHTML = "<svg width='0' height='0'>${inkFilter("ink-day", 1.15, 1.02)}${inkFilter("ink-night", 1.05, 0.95)}</svg>"
                onDispose { }
            }
        },
    )
}

private fun inkFilter(
    id: String,
    contrast: Double,
    brightness: Double,
): String {
    val saturation = 0.15
    val luma = listOf(0.299, 0.587, 0.114)
    val rows =
        (0..2).joinToString(" ") { row ->
            val factors = luma.mapIndexed { i, share -> contrast * brightness * (share * (1 - saturation) + if (i == row) saturation else 0.0) }
            (factors + 0.0 + (0.5 - 0.5 * contrast)).joinToString(" ")
        }
    return "<filter id='$id' color-interpolation-filters='sRGB'><feColorMatrix values='$rows 0 0 0 1 0'/></filter>"
}

/** A screen of the app, `KomiScaffold`: its bar, and its content over the squared paper. */
@Composable
fun Screen(
    title: String,
    topBar: @Composable () -> Unit,
    screentone: Boolean = false,
    content: @Composable () -> Unit,
) {
    LaunchedEffect(title) { document.title = title }
    Paper(screentone)
    topBar()
    content()
}

val PaperStyle =
    CssStyle.base {
        // Stays in place while the screen scrolls over it, and takes no room
        Modifier
            .position(Position.Sticky)
            .top(0.px)
            .height(100.vh)
            .margin(bottom = (-100).vh)
            .pointerEvents(PointerEvents.None)
            // Under what is on the screen, over the background of the nearest `isolation`
            .zIndex(-1)
    }

@Composable
fun Paper(screentone: Boolean = false) {
    Div(PaperStyle.toModifier().then(GridPaperStyle.toModifier()).ariaHidden().toAttrs()) {
        if (screentone) Div(ScreentoneFillStyle.toModifier().toAttrs())
    }
}
