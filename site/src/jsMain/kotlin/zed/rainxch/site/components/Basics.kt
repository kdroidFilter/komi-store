package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.CSSLengthOrPercentageNumericValue
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.css.TextOverflow
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.modifiers.ariaHidden
import com.varabyte.kobweb.compose.ui.modifiers.ariaLabel
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.classNames
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.overflowWrap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.role
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.textOverflow
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.navigation.Anchor
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.ATarget
import org.jetbrains.compose.web.attributes.ButtonType
import org.jetbrains.compose.web.attributes.disabled
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.attributes.type
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.css.CSSColorValue
import org.jetbrains.compose.web.css.Color
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.ContentBuilder
import org.jetbrains.compose.web.dom.Pre
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.TagElement
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.theme.TextRole

/** The app's text. [tag] is its element: `h1`, `p`… where the page needs one. */
@Composable
fun KomiText(
    text: String,
    modifier: Modifier = Modifier,
    role: TextRole = TextRole.Body,
    color: CSSColorValue? = null,
    maxLines: Int = Int.MAX_VALUE,
    ellipsis: Boolean = false,
    textAlign: TextAlign? = null,
    tag: String = "div",
) {
    TagElement<HTMLElement>(
        tag,
        Modifier
            .classNames(role.cssClass)
            .display(DisplayStyle.Block)
            .then(color?.let { Modifier.color(it) } ?: Modifier)
            .then(textAlign?.let { Modifier.textAlign(it) } ?: Modifier)
            .lines(maxLines, ellipsis)
            .then(modifier)
            .toAttrs(),
    ) {
        // A box that counts its lines doesn't trim the last one: what it holds does
        if (maxLines in 2..<Int.MAX_VALUE) {
            Span(Modifier.display(DisplayStyle.Block).styleModifier { property("text-box", "trim-both text") }.toAttrs()) { Text(text) }
        } else {
            Text(text)
        }
    }
}

/** `maxLines` and `TextOverflow.Ellipsis`. */
fun Modifier.lines(
    maxLines: Int,
    ellipsis: Boolean = true,
): Modifier =
    when {
        maxLines == Int.MAX_VALUE -> whiteSpace(WhiteSpace.PreWrap).overflowWrap(OverflowWrap.Anywhere)

        maxLines == 1 ->
            whiteSpace(WhiteSpace.Pre).minWidth(0.px).thenIf(ellipsis) {
                Modifier.overflow { x(Overflow.Clip) }.textOverflow(TextOverflow.Ellipsis)
            }

        else ->
            overflow(Overflow.Hidden).overflowWrap(OverflowWrap.Anywhere).styleModifier {
                property("display", "-webkit-box") // no type for `line-clamp`
                property("-webkit-line-clamp", maxLines)
                property("-webkit-box-orient", "vertical")
                property("text-box", "normal")
            }
    }

/** An icon of the color of the text around it. */
@Composable
fun KomiIcon(
    icon: IconData,
    modifier: Modifier = Modifier,
    size: CSSLengthOrPercentageNumericValue? = 24.px,
    label: String? = null,
) {
    key(icon.body) {
        Span(
            Modifier
                .display(DisplayStyle.Block)
                .then(size?.let { Modifier.size(it) } ?: Modifier)
                .flexShrink(0)
                .then(if (label != null) Modifier.role("img").ariaLabel(label) else Modifier.ariaHidden())
                .thenIf(icon.mirrored) { Modifier.classNames("mirrored") }
                .then(modifier)
                .toAttrs {
                    ref { element ->
                        element.innerHTML = """<svg viewBox="${icon.viewBox}" width="100%" height="100%" """ +
                            """fill="currentColor" style="display:block">${icon.body}</svg>"""
                        onDispose { }
                    }
                },
        )
    }
}

// Under every other style, whatever their order
@CssLayer("base")
val LinkStyle =
    CssStyle.base {
        Modifier.display(DisplayStyle.Block).color(Color.currentColor).textDecorationLine(TextDecorationLine.None)
    }

/** A link to a page of the site, through the router. */
@Composable
fun SiteLink(
    href: String,
    modifier: Modifier = Modifier,
    content: ContentBuilder<HTMLAnchorElement>,
) {
    Anchor(href, LinkStyle.toModifier().then(modifier).toAttrs(), content = content)
}

/** A link that does something else when it is simply clicked; it opens in a new tab as any other. */
@Composable
fun ActionLink(
    href: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: ContentBuilder<HTMLAnchorElement>,
) {
    A(
        BasePath.prependTo(href),
        LinkStyle.toModifier().then(modifier).toAttrs {
            onClick { event ->
                if (!event.ctrlKey && !event.metaKey && !event.shiftKey && !event.altKey) {
                    event.preventDefault()
                    onClick()
                }
            }
        },
        content,
    )
}

/** A link to another site, in a new tab. */
@Composable
fun ExternalLink(
    url: String,
    modifier: Modifier = Modifier,
    content: ContentBuilder<HTMLAnchorElement>,
) {
    A(
        url,
        LinkStyle.toModifier().then(modifier).toAttrs {
            target(ATarget.Blank)
            attr("rel", "noopener")
        },
        content,
    )
}

// Under every other style, whatever their order
@CssLayer("base")
val PlainButtonStyle =
    CssStyle.base {
        Modifier
            .display(DisplayStyle.Block)
            .margin(0.px)
            .padding(0.px)
            .border(0.px, LineStyle.None, Color.currentColor)
            .backgroundColor(Colors.Transparent)
            .color(Color.currentColor)
            .textAlign(TextAlign.Start)
    }

/** A button without a look of its own. */
@Composable
fun PlainButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: ContentBuilder<HTMLButtonElement>,
) {
    Button(
        PlainButtonStyle.toModifier().then(modifier).toAttrs {
            type(ButtonType.Button)
            if (!enabled) disabled()
            onClick { onClick() }
        },
        content,
    )
}
