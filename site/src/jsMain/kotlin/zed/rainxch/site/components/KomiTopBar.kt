package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.VisitedPages
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga

/** The bar of a screen, which stays at the top of what scrolls. */
@CssLayer("component-styles")
val TopBarStyle =
    CssStyle {
        base {
            Modifier.position(Position.Sticky).top(0.px).zIndex(10).backgroundColor(Palette.Background.value()).styleModifier {
                property("padding-top", "env(safe-area-inset-top)") // no type for `env`
            }
        }
        manga { Modifier.borderBottom(3.px, LineStyle.Solid, Palette.Outline.value()) }
        manga(".compact") { Modifier.backgroundColor(Palette.Surface.value()) }
    }

val TopBarRowStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Relative)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(11.px)
                .overflow { x(Overflow.Clip) }
                .padding(top = 8.px, leftRight = 16.px, bottom = 12.px)
        }
        cssRule(".compact") { Modifier.overflow(Overflow.Clip).minHeight(54.px).padding(topBottom = 0.px, leftRight = 8.px) }
        cssRule(".search") { Modifier.gap(10.px).padding(topBottom = 12.px, leftRight = 16.px) }
        classic { Modifier.minHeight(64.px).padding(topBottom = 0.px, leftRight = 16.px) }
        classic(".search") { Modifier.padding(topBottom = 12.px, leftRight = 16.px) }
        // The tab card has the actions of a tab; the title stays for the screen readers
        cssRule(CSSMediaQuery.Raw(WindowSize.PHONE), ":is([data-personality=classic] .tab *)") {
            Modifier.position(Position.Absolute).size(1.px).minHeight(1.px).padding(0.px).overflow(Overflow.Hidden).opacity(0)
        }
    }

/** The room of an action of a bar, whose hard shadow goes over the edge of the target. */
val TopBarActionsStyle = CssStyle.base { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).flexShrink(0) }

@Composable
fun KomiTopBar(
    title: String,
    titleAccent: String? = null,
    subtitle: String? = null,
    compact: Boolean = false,
    centerTitle: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    backTo: String? = null,
    onBack: (() -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    fab: (@Composable () -> Unit)? = null,
    below: @Composable () -> Unit = {},
) {
    val back: (@Composable () -> Unit)? = if (backTo == null && onBack == null) null else ({ BackButton(backTo ?: SiteRoutes.EXPLORE, onBack) })
    // Away from the tabs, the Classic look has them at the bottom, and keeps the title only
    val floating = back != null && !isManga()
    if (!floating || title.isNotEmpty()) {
        TitleBar(title, titleAccent, subtitle, compact, centerTitle, leading, back.takeUnless { floating }, actions.takeUnless { floating }, below)
    }
    if (floating) ActionBar(back, actions, fab)
}

@Composable
private fun TitleBar(
    title: String,
    titleAccent: String?,
    subtitle: String?,
    compact: Boolean,
    centerTitle: Boolean,
    leading: (@Composable () -> Unit)?,
    back: (@Composable () -> Unit)?,
    actions: (@Composable () -> Unit)?,
    below: @Composable () -> Unit,
) {
    val size = if (compact) Modifier.classNames("compact") else Modifier
    Header(TopBarStyle.toModifier().then(size).toAttrs()) {
        Div(TopBarRowStyle.toModifier().then(SpeedLinesStyle.toModifier()).then(size).toAttrs()) {
            leading?.invoke()
            back?.invoke()
            Div(
                Modifier
                    .display(DisplayStyle.Flex)
                    .flexDirection(FlexDirection.Column)
                    .flex(1, 1, 0.px)
                    .minWidth(0.px)
                    .gap(2.px)
                    .alignItems(if (centerTitle) AlignItems.Center else AlignItems.Stretch)
                    .toAttrs(),
            ) {
                if (title.isNotEmpty()) TopBarTitle(title, titleAccent, compact)
                subtitle?.let {
                    KomiText(it, role = if (isManga()) TextRole.Overline else TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true)
                }
            }
            actions?.let { Div(TopBarActionsStyle.toModifier().toAttrs()) { it() } }
        }
        below()
    }
}

/** The title, with the word that takes the accent color in the Manga look. */
@Composable
private fun TopBarTitle(
    title: String,
    accent: String?,
    compact: Boolean,
) {
    val role = if (isManga() || compact) TextRole.ScreenTitle else TextRole.Display
    val start = accent?.takeIf { isManga() }?.let { title.indexOf(it, ignoreCase = true) } ?: -1
    H1(Modifier.classNames(role.cssClass).color(Palette.OnSurface.value()).lines(1).toAttrs()) {
        if (accent == null || start < 0) {
            Text(title)
        } else {
            Text(title.take(start))
            Span(Modifier.color(Palette.Primary.value()).toAttrs()) { Text(title.substring(start, start + accent.length)) }
            Text(title.drop(start + accent.length))
        }
    }
}

/** The title of a page whose picture has none: for screen readers and search engines. */
@Composable
fun HiddenTitle(title: String) {
    H1(
        Modifier
            .position(Position.Absolute)
            .size(1.px)
            .overflow(Overflow.Hidden)
            .whiteSpace(WhiteSpace.NoWrap)
            // clip-path has no type
            .styleModifier { property("clip-path", "inset(50%)") }
            .toAttrs(),
    ) { Text(title) }
}

/** Goes back in the history, or to [fallback] when the visitor came straight to this page. */
@Composable
fun rememberBack(fallback: String): () -> Unit {
    val router = rememberPageContext().router
    return { if (VisitedPages.canGoBack) window.history.back() else router.navigateTo(fallback) }
}

/** Goes back in the history, or to [fallback] when the visitor came straight to this page. */
@Composable
fun BackButton(
    fallback: String,
    onBack: (() -> Unit)? = null,
) {
    val back = onBack ?: rememberBack(fallback)
    val label = stringResource(Texts.navigate_back)
    if (isManga()) {
        KomiIconButton(Icons.AutoMirrored.Filled.ArrowBack, label, back)
    } else {
        CookieButton(Icons.AutoMirrored.Rounded.ArrowBack, label, back)
    }
}

/** A bar whose title is a search field. */
@Composable
fun KomiSearchBar(
    leading: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    below: @Composable () -> Unit = {},
    field: @Composable () -> Unit,
) {
    Header(TopBarStyle.toModifier().toAttrs()) {
        Div(TopBarRowStyle.toModifier().classNames("search").toAttrs()) {
            leading?.invoke()
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) { field() }
            actions?.let { Div(TopBarActionsStyle.toModifier().toAttrs()) { it() } }
        }
        below()
    }
}
