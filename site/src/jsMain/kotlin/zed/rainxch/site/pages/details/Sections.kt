package zed.rainxch.site.pages.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.Width
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.functions.LinearGradient
import com.varabyte.kobweb.compose.css.functions.linearGradient
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Section
import zed.rainxch.core.domain.model.account.github.GithubRelease
import zed.rainxch.core.domain.utils.applyThemeAwareImages
import zed.rainxch.core.domain.utils.separateAdjacentImageLinks
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.formatIsoDateOrRaw
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.core.presentation.utils.shortCount
import zed.rainxch.details.domain.model.RepoStats
import zed.rainxch.details.presentation.utils.ReadmeLink
import zed.rainxch.details.presentation.utils.readmeLinks
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.CornerStyle
import zed.rainxch.site.components.FitText
import zed.rainxch.site.components.FrameStyle
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.Markdown
import zed.rainxch.site.components.NativeResizeObserver
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.SiteLink
import zed.rainxch.site.components.Tooltip
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.LocalLook
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.faded

val StatsGridStyle =
    CssStyle.base { Modifier.display(DisplayStyle.Grid).gap(10.px).gridTemplateColumns { repeat(3) { minmax(0.px, 1.fr) } } }

/** The stats of a repository; the issues and the security advisories have their page. */
@Composable
internal fun StatsSection(
    stats: RepoStats,
    issuesHref: String?,
    securityHref: String?,
) {
    Section(Modifier.margin(top = 20.px).toAttrs()) {
        KomiText(stringResource(Texts.details_stats_section), Modifier.margin(bottom = 10.px), TextRole.SectionTitle, tag = "h2")
        Div(StatsGridStyle.toModifier().toAttrs()) {
            Count(stringResource(Texts.forks), stats.forks.toLong())
            Count(stringResource(Texts.stars), stats.stars.toLong())
            Count(stringResource(Texts.issues), stats.openIssues.toLong(), issuesHref)
            Count(stringResource(Texts.downloads), stats.totalDownloads)
            Fact(stringResource(Texts.license), stats.license ?: stringResource(Texts.license_none))
            securityHref?.let { Fact(stringResource(Texts.repo_pages_details_security_button), stringResource(Texts.repo_pages_details_security_value), it) }
        }
    }
}

/** A count, shortened: its tooltip has it whole. */
@Composable
private fun Count(
    label: String,
    count: Long,
    href: String? = null,
) {
    val short = shortCount(count)?.let { stringResource(it) }
    val tile = @Composable { StatTile(label, href) { FitText(short ?: count.toString(), TextRole.Numeral, 12) } }
    if (short == null) tile() else Tooltip(count.toString()) { tile() }
}

@Composable
private fun Fact(
    label: String,
    value: String,
    href: String? = null,
) {
    StatTile(label, href) { KomiText(value, role = TextRole.CardTitle, maxLines = 1, ellipsis = true) }
}

@Composable
private fun StatTile(
    label: String,
    href: String?,
    value: @Composable () -> Unit,
) {
    val look = FrameStyle.toModifier().height(100.percent).boxSizing(BoxSizing.BorderBox)
    val content = @Composable {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).color(Palette.OnSurfaceVariant.value()).toAttrs()) {
            KomiText(label, role = TextRole.LabelSmall, maxLines = 1, ellipsis = true)
            if (href != null) KomiIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, size = 16.px)
        }
        value()
    }
    if (href == null) Div(look.toAttrs()) { content() } else SiteLink(href, look.then(RippleStyle.toModifier())) { content() }
}

/** The name of a release and its date, over its notes. */
@Composable
internal fun ReleaseTitle(
    tag: String,
    date: String,
    modifier: Modifier = Modifier,
) {
    Div(modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).toAttrs()) {
        KomiText(tag, Modifier.flex(1, 1, 0.px), TextRole.CardTitle, Palette.Primary.value(), maxLines = 1, ellipsis = true, tag = "h3")
        KomiText(date, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1)
    }
}

val NotesStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).maxHeight(40.vh).overflow(Overflow.Hidden) }
        cssRule(".cut::after") {
            val color = Palette.Background.value()
            Modifier
                .content("")
                .position(Position.Absolute)
                .bottom(0.px)
                .left(0.px)
                .right(0.px)
                .height(140.px)
                .pointerEvents(PointerEvents.None)
                .backgroundImage(
                    linearGradient(LinearGradient.Direction.ToBottom) {
                        add(color.faded(0))
                        add(color.faded(10), 35.percent)
                        add(color.faded(35), 60.percent)
                        add(color.faded(70), 80.percent)
                        add(color)
                    },
                )
        }
    }

/** The start of the notes of a release; [href] has them whole. */
@Composable
internal fun WhatsNewSection(
    release: GithubRelease,
    href: String,
) {
    var cut by remember(release.id) { mutableStateOf(false) }
    Section(Modifier.margin(top = 20.px).toAttrs()) {
        KomiText(stringResource(Texts.whats_new), Modifier.margin(bottom = 16.px), TextRole.SectionTitle, tag = "h2")
        ReleaseTitle(
            release.tagName,
            formatIsoDateOrRaw(release.publishedAt),
            CornerStyle.toModifier().padding(topBottom = 10.px, leftRight = 14.px).backgroundColor(Palette.Surface.value()),
        )
        Div(
            NotesStyle.toModifier().margin(top = 36.px).thenIf(cut) { Modifier.classNames("cut") }.toAttrs {
                ref { notes ->
                    val observer = NativeResizeObserver { cut = notes.scrollHeight > notes.clientHeight }
                    observer.observe(notes)
                    notes.firstElementChild?.let(observer::observe)
                    onDispose { observer.disconnect() }
                }
            },
        ) { Markdown(readable(release.description ?: stringResource(Texts.no_release_notes))) }
        if (cut) {
            SiteLink(
                href,
                CornerSmallStyle
                    .toModifier()
                    .then(RippleStyle.toModifier())
                    .display(DisplayStyle.Flex)
                    .alignItems(AlignItems.Center)
                    .gap(8.px)
                    .width(Width.FitContent)
                    .margin(top = 12.px, leftRight = autoLength)
                    .padding(topBottom = 12.px, leftRight = 22.px)
                    .backgroundColor(Palette.OnSurface.value())
                    .color(Palette.Surface.value()),
            ) {
                KomiText(stringResource(Texts.read_more), role = TextRole.CardTitle, maxLines = 1)
                KomiIcon(Icons.AutoMirrored.Filled.ArrowForward, size = 18.px)
            }
        }
    }
}

/** The readme; [aboutHref] is the page that translates it. */
@Composable
internal fun AboutSection(
    readme: String,
    language: String?,
    aboutHref: String,
) {
    val router = rememberPageContext().router
    Section(Modifier.margin(top = 20.px).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).margin(bottom = 14.px).toAttrs()) {
            KomiText(stringResource(Texts.about_this_app), role = TextRole.SectionTitle, tag = "h2")
            language?.let { KomiText(it, role = TextRole.Caption, color = Palette.Outline.value()) }
        }
        val onLink =
            remember(aboutHref) {
                { url: String ->
                    val translation = readmeLinks(url).firstNotNullOfOrNull { it as? ReadmeLink.Translation }
                    translation?.let { router.navigateTo("$aboutHref${if ('?' in aboutHref) '&' else '?'}translate=${it.languageCode}") }
                    translation != null
                }
            }
        Markdown(readable(readme), onLink = onLink)
    }
}

/** The pictures for the theme on the screen, each on its line. */
@Composable
internal fun readable(markdown: String): String {
    val isDark = LocalLook.current.isDark
    return remember(markdown, isDark) { separateAdjacentImageLinks(applyThemeAwareImages(markdown, isDark)) }
}
