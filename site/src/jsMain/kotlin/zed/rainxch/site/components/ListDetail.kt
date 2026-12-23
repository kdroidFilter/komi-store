package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.varabyte.kobweb.browser.uri.encodeURIComponent
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.CSSLengthOrPercentageNumericValue
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.OverscrollBehavior
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.css.TouchAction
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.navigation.remove
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.selectors.after
import com.varabyte.kobweb.silk.style.selectors.before
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.document
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Section
import org.w3c.dom.HTMLElement
import org.w3c.dom.pointerevents.PointerEvent
import zed.rainxch.core.presentation.model.GithubRepoSummaryUi
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.pages.details.RepoDetails
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize

/** The repository shown beside a list, in the address of the list's page: `?repo=owner/name`. */
data class ShownRepo(
    val owner: String,
    val name: String,
    val host: String?,
)

class ListDetailState(
    private val ctx: PageContext,
) {
    val shown: ShownRepo?
        get() {
            val (owner, name) = ctx.route.queryParams["repo"]?.split('/')?.takeIf { it.size == 2 } ?: return null
            return ShownRepo(owner, name, ctx.route.queryParams["host"])
        }

    fun show(repo: GithubRepoSummaryUi) =
        go(
            "repo" to "${repo.owner.login}/${repo.name}",
            "host" to repo.sourceHost.takeUnless { it == "github.com" },
        )

    fun close() = go("repo" to null, "host" to null)

    /** Changes the parameters of the address: null removes one. */
    fun go(vararg changes: Pair<String, String?>) {
        val query =
            (ctx.route.queryParams + changes)
                .entries
                .filter { it.value != null }
                .joinToString("&") { "${it.key}=${encodeURIComponent(it.value!!)}" }
        ctx.router.navigateTo(BasePath.remove(ctx.route.path) + if (query.isEmpty()) "" else "?$query")
    }
}

@Composable
fun rememberListDetail(): ListDetailState {
    val ctx = rememberPageContext()
    return remember(ctx) { ListDetailState(ctx) }
}

/** The list's width until the visitor drags the handle. */
val ListShare by StyleVariable<CSSLengthOrPercentageNumericValue>(46.vw)

val ListPaneStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).minWidth(0.px).minHeight(100.vh) }
        cssRule(WindowSize.Panes) {
            // The detail keeps 600 px
            Modifier.flexShrink(0).styleModifier { property("width", "clamp(480px, var(--list-width, ${ListShare.value()}), 100% - 600px)") }
        }
    }

val DetailPaneStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.None) }
        cssRule(WindowSize.Panes) {
            Modifier
                .display(DisplayStyle.Block)
                .position(Position.Sticky)
                .top(0.px)
                .height(100.vh)
                .flex(1, 1, 0.px)
                .minWidth(0.px)
                .overflow { x(Overflow.Clip); y(Overflow.Auto) }
                .overscrollBehavior(OverscrollBehavior.Contain)
        }
    }

val PaneHandleStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.None) }
        cssRule(WindowSize.Panes) {
            Modifier
                .display(DisplayStyle.Block)
                .position(Position.Sticky)
                .top(0.px)
                .zIndex(11)
                .size(10.px, 100.vh)
                .flexShrink(0)
                .cursor(Cursor.ColumnResize)
                .touchAction(TouchAction.None)
        }
        before { Modifier.content("").position(Position.Absolute).left(4.5.px).size(1.px, 100.percent).backgroundColor(Palette.Divider.value()) }
        after {
            Modifier
                .content("")
                .position(Position.Absolute)
                .left(3.px)
                .top(50.percent)
                .size(4.px, 36.px)
                .margin(top = (-18).px)
                .borderRadius(2.px)
                .backgroundColor(Palette.OutlineVariant.value())
        }
    }

/**
 * `AdaptiveListDetailScaffold`: the list alone, or, when the window has room, the repository chosen beside it. The
 * list scrolls with the window, the detail in its own pane.
 */
@Composable
fun ListDetail(
    state: ListDetailState,
    // The app measures its first screen before it has its sidebar: its 46 % are the window's
    listShare: CSSLengthOrPercentageNumericValue = 46.vw,
    list: @Composable () -> Unit,
) {
    val panes = WindowSize.hasPanes()
    Div(Modifier.thenIf(panes) { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.FlexStart) }.toAttrs()) {
        Div(ListPaneStyle.toModifier().setVariable(ListShare, listShare).toAttrs()) { list() }
        if (panes) {
            PaneHandle()
            Section(DetailPaneStyle.toModifier().toAttrs()) {
                val shown = state.shown
                if (shown == null) EmptyPane() else key(shown) { RepoDetails(shown, onClose = state::close) }
            }
        }
    }
}

@Composable
private fun PaneHandle() {
    fun resize(width: Double) = document.documentElement!!.unsafeCast<HTMLElement>().style.setProperty("--list-width", "${width}px")
    Div(
        PaneHandleStyle
            .toModifier()
            .role("separator")
            .tabIndex(0)
            .attrsModifier {
                attr("aria-orientation", "vertical")
                addEventListener("pointerdown") { event ->
                    val pointer = event.nativeEvent.unsafeCast<PointerEvent>()
                    pointer.preventDefault()
                    (event.currentTarget as HTMLElement).setPointerCapture(pointer.pointerId)
                }
                addEventListener("pointermove") { event ->
                    val pointer = event.nativeEvent.unsafeCast<PointerEvent>()
                    val handle = event.currentTarget as HTMLElement
                    if (handle.hasPointerCapture(pointer.pointerId)) {
                        resize(pointer.clientX - 5.0 - handle.parentElement!!.getBoundingClientRect().left)
                    }
                }
                onKeyDown { event ->
                    val step = when (event.key) { "ArrowLeft" -> -24; "ArrowRight" -> 24; else -> return@onKeyDown }
                    event.preventDefault()
                    resize((event.currentTarget as HTMLElement).previousElementSibling!!.getBoundingClientRect().width + step)
                }
            }.toAttrs(),
    )
}

@Composable
private fun EmptyPane() {
    Div(CenteredStyle.toModifier().minHeight(100.percent).padding(32.px).toAttrs()) {
        KomiIcon(Icons.Outlined.OpenInBrowser, Modifier.color(Palette.Outline.value()), 56.px)
        KomiText(stringResource(Texts.adaptive_pick_repo_title), Modifier.margin(top = 14.px), TextRole.ItemTitle, Palette.OnSurfaceVariant.value(), tag = "h2")
        KomiText(stringResource(Texts.adaptive_pick_repo_subtitle), Modifier.margin(top = 4.px), color = Palette.Outline.value(), tag = "p")
    }
}
