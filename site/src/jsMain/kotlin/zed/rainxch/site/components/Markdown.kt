package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontStyle
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.css.TextOverflow
import com.varabyte.kobweb.compose.css.TextTransform
import com.varabyte.kobweb.compose.css.VerticalAlign
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.css.functions.max
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import dev.snipme.highlights.Highlights
import dev.snipme.highlights.model.BoldHighlight
import dev.snipme.highlights.model.ColorHighlight
import dev.snipme.highlights.model.SyntaxLanguage
import dev.snipme.highlights.model.SyntaxThemes
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.browser.document
import kotlinx.coroutines.delay
import org.intellij.markdown.IElementType
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.findChildOfType
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.flavours.gfm.GFMTokenTypes
import org.intellij.markdown.html.entities.EntityConverter
import org.intellij.markdown.parser.LinkMap
import org.intellij.markdown.parser.MarkdownParser
import org.jetbrains.compose.web.attributes.ATarget
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.disabled
import org.jetbrains.compose.web.attributes.rows
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Br
import org.jetbrains.compose.web.dom.Code
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Pre
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.TagElement
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLImageElement
import zed.rainxch.core.presentation.components.markdown.GithubAlertKind
import zed.rainxch.core.presentation.components.markdown.MAX_HIGHLIGHTABLE_CHARS
import zed.rainxch.core.presentation.components.markdown.decodeDetailsSummary
import zed.rainxch.core.presentation.components.markdown.extractFenceContent
import zed.rainxch.core.presentation.components.markdown.infoStringForDetails
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.LocalLook
import zed.rainxch.site.theme.Material
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.manga

/** What the parts of a document share: its text, its reference links, and what the page does with a link. */
private class Document(
    val content: String,
    val references: LinkMap,
    val onLink: ((String) -> Boolean)?,
) {
    fun textOf(node: ASTNode): String = unescape(node.getTextInNode(content).toString())
}

/**
 * Text in Markdown (GitHub's), as the app draws it. Its HTML is not rendered. [onLink] is asked first when a link is
 * clicked: false leaves it to the browser.
 */
@Composable
fun Markdown(
    content: String,
    modifier: Modifier = Modifier,
    onLink: ((String) -> Boolean)? = null,
) {
    val root = remember(content) { MarkdownParser(GFMFlavourDescriptor()).buildMarkdownTreeFromString(content) }
    val document = remember(root, onLink) { Document(content, LinkMap.buildLinkMap(root, content), onLink) }
    Div(MarkdownStyle.toModifier().then(modifier).toAttrs()) {
        var gap = 0
        root.children.forEach { node ->
            // Every node takes 2 px, the ends of lines too
            gap += 2
            if (node.isDrawn) {
                Block(document, node, Modifier.margin(top = gap.px))
                gap = 0
            }
        }
    }
}

private val headingRoles =
    mapOf(
        MarkdownElementTypes.ATX_1 to TextRole.ScreenTitle,
        MarkdownElementTypes.SETEXT_1 to TextRole.ScreenTitle,
        MarkdownElementTypes.ATX_2 to TextRole.SectionTitle,
        MarkdownElementTypes.SETEXT_2 to TextRole.SectionTitle,
        MarkdownElementTypes.ATX_3 to TextRole.CardTitle,
        MarkdownElementTypes.ATX_4 to TextRole.Label,
        MarkdownElementTypes.ATX_5 to TextRole.Label,
        MarkdownElementTypes.ATX_6 to TextRole.LabelSmall,
    )

private val blocks =
    headingRoles.keys +
        setOf(
            MarkdownElementTypes.PARAGRAPH,
            MarkdownElementTypes.UNORDERED_LIST,
            MarkdownElementTypes.ORDERED_LIST,
            MarkdownElementTypes.BLOCK_QUOTE,
            MarkdownElementTypes.CODE_FENCE,
            MarkdownElementTypes.CODE_BLOCK,
            MarkdownElementTypes.IMAGE,
            MarkdownTokenTypes.TEXT,
            MarkdownTokenTypes.HORIZONTAL_RULE,
            GFMElementTypes.TABLE,
        )

private val ASTNode.isDrawn: Boolean get() = type in blocks

@Composable
private fun Block(
    document: Document,
    node: ASTNode,
    modifier: Modifier = Modifier,
) {
    val headingRole = headingRoles[node.type]
    when {
        headingRole != null -> {
            // The page has its own title: the ones of the document come under it
            val level = (headingRoles.keys.indexOf(node.type).let { if (it < 4) it / 2 + 1 else it - 1 } + 1).coerceAtMost(6)
            val text = node.children.find { it.type == MarkdownTokenTypes.ATX_CONTENT || it.type == MarkdownTokenTypes.SETEXT_CONTENT }
            TagElement<HTMLElement>("h$level", modifier.id(anchorOf(node.getTextInNode(document.content).toString())).classNames(headingRole.cssClass).toAttrs()) {
                text?.let { Inline(document, it.children.dropWhile { child -> child.type == MarkdownTokenTypes.WHITE_SPACE }) }
            }
        }

        node.type == MarkdownElementTypes.PARAGRAPH || node.type == MarkdownTokenTypes.TEXT ->
            P(modifier.classNames(TextRole.Reading.cssClass).toAttrs()) { Inline(document, if (node.children.isEmpty()) listOf(node) else node.children) }

        node.type == MarkdownElementTypes.UNORDERED_LIST -> Ul(modifier.toAttrs()) { ListItems(document, node) }

        node.type == MarkdownElementTypes.ORDERED_LIST -> {
            val first = node.children.firstOrNull { it.type == MarkdownElementTypes.LIST_ITEM }?.let(document::textOf)?.takeWhile(Char::isDigit)?.toIntOrNull() ?: 1
            Ol(modifier.toAttrs { attr("start", first.toString()) }) { ListItems(document, node, first) }
        }

        node.type == MarkdownElementTypes.BLOCK_QUOTE -> {
            val alert = remember(node) { GithubAlertKind.parse(node.getTextInNode(document.content).toString()) }
            if (alert == null) Quote(document, node, modifier) else Alert(alert, modifier)
        }

        node.type == MarkdownElementTypes.CODE_FENCE -> Fence(document, node, modifier)

        node.type == MarkdownElementTypes.CODE_BLOCK ->
            CodeBlock(node.getTextInNode(document.content).toString().replaceIndent(), SyntaxLanguage.DEFAULT, modifier)

        node.type == MarkdownElementTypes.IMAGE -> Picture(document, node)

        node.type == MarkdownTokenTypes.HORIZONTAL_RULE -> Divider(1, Palette.OutlineVariant.value(), modifier = modifier)

        node.type == GFMElementTypes.TABLE -> Table(document, node, modifier)
    }
}

@Composable
private fun ListItems(
    document: Document,
    list: ASTNode,
    first: Int? = null,
) {
    list.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }.forEachIndexed { index, item ->
        val box = item.children.find { it.type == GFMTokenTypes.CHECK_BOX }
        Li {
            if (box != null) {
                Input(InputType.Checkbox) {
                    checked("x" in document.textOf(box).lowercase())
                    disabled()
                }
            } else {
                Span(Modifier.classNames(TextRole.Reading.cssClass).ariaHidden().toAttrs()) { Text(if (first == null) "• " else "${first + index}. ") }
            }
            Div { item.children.filter { it.isDrawn }.forEach { Block(document, it) } }
        }
    }
}

@Composable
private fun Quote(
    document: Document,
    node: ASTNode,
    modifier: Modifier,
) {
    TagElement<HTMLElement>("blockquote", modifier.toAttrs()) {
        node.children.forEach { child ->
            if (child.type == MarkdownTokenTypes.EOL) Div(Modifier.height(24.px).toAttrs()) else if (child.isDrawn) Block(document, child)
        }
    }
}

@Composable
private fun Alert(
    alert: GithubAlertKind.Match,
    modifier: Modifier,
) {
    val look = alert.kind.look
    Div(modifier.classNames("alert").backgroundColor(look.container).color(look.content).toAttrs()) {
        Div(Modifier.classNames("alert-title").color(look.accent).toAttrs()) {
            KomiIcon(look.icon, size = 18.px)
            KomiText(stringResource(look.label), role = TextRole.Label)
        }
        if (alert.body.isNotBlank()) Markdown(alert.body, Modifier.padding(top = 6.px))
    }
}

private class AlertLook(
    val container: CSSColorValue,
    val content: CSSColorValue,
    val accent: CSSColorValue,
    val icon: IconData,
    val label: TextKey,
)

private val GithubAlertKind.look: AlertLook
    get() =
        when (this) {
            GithubAlertKind.NOTE -> secondaryAlert(Icons.Outlined.Info, Texts.markdown_alert_note)
            GithubAlertKind.TIP -> tertiaryAlert(Icons.Outlined.Lightbulb, Texts.markdown_alert_tip)
            GithubAlertKind.IMPORTANT ->
                AlertLook(
                    Material.PrimaryContainer.value(),
                    Material.OnPrimaryContainer.value(),
                    Material.Primary.value(),
                    Icons.Outlined.Campaign,
                    Texts.markdown_alert_important,
                )
            GithubAlertKind.WARNING -> tertiaryAlert(Icons.Outlined.Warning, Texts.markdown_alert_warning)
            GithubAlertKind.CAUTION ->
                AlertLook(
                    Material.ErrorContainer.value(),
                    Material.OnErrorContainer.value(),
                    Material.Error.value(),
                    Icons.Outlined.Report,
                    Texts.markdown_alert_caution,
                )
        }

private fun secondaryAlert(
    icon: IconData,
    label: TextKey,
) = AlertLook(Material.SecondaryContainer.value(), Material.OnSecondaryContainer.value(), Material.Secondary.value(), icon, label)

private fun tertiaryAlert(
    icon: IconData,
    label: TextKey,
) = AlertLook(Material.TertiaryContainer.value(), Material.OnTertiaryContainer.value(), Material.Tertiary.value(), icon, label)

@Composable
private fun Fence(
    document: Document,
    node: ASTNode,
    modifier: Modifier,
) {
    val (language, code) = remember(node) { extractFenceContent(node, document.content) }
    val summary = node.children.find { it.type == MarkdownTokenTypes.FENCE_LANG }?.let { infoStringForDetails(it.getTextInNode(document.content).toString()) }
    if (summary == null) {
        CodeBlock(code, language, modifier)
        return
    }
    TagElement<HTMLElement>("details", modifier.toAttrs()) {
        TagElement<HTMLElement>("summary", null) {
            KomiIcon(Icons.Filled.ExpandMore, Modifier.color(Palette.OnSurfaceVariant.value()), 20.px)
            KomiText(decodeDetailsSummary(summary).ifBlank { "Details" }, role = TextRole.Label)
        }
        Markdown(code.trim(), Modifier.padding(topBottom = 8.px, leftRight = 12.px), document.onLink)
    }
}

@Composable
private fun CodeBlock(
    code: String,
    language: SyntaxLanguage,
    modifier: Modifier,
) {
    val isDark = LocalLook.current.isDark
    var runs by remember(code) { mutableStateOf(listOf(CodeRun(code))) }
    LaunchedEffect(code, language, isDark) {
        if (language == SyntaxLanguage.DEFAULT || code.length > MAX_HIGHLIGHTABLE_CHARS) return@LaunchedEffect
        delay(1.milliseconds) // The text shows first
        runs = highlight(code, language, isDark)
    }
    Pre(modifier.classNames(TextRole.Mono.cssClass).tabIndex(0).toAttrs()) {
        Code {
            runs.forEach { run ->
                if (run.color == null && !run.bold) {
                    Text(run.text)
                } else {
                    Span(
                        Modifier
                            .then(run.color?.let { Modifier.color(it) } ?: Modifier)
                            .thenIf(run.bold) { Modifier.fontWeight(FontWeight.Bold) }
                            .toAttrs(),
                    ) { Text(run.text) }
                }
            }
        }
    }
}

private class CodeRun(
    val text: String,
    val color: CSSColorValue? = null,
    val bold: Boolean = false,
)

private fun highlight(
    code: String,
    language: SyntaxLanguage,
    isDark: Boolean,
): List<CodeRun> {
    val colors = arrayOfNulls<Int>(code.length)
    val bold = BooleanArray(code.length)
    Highlights
        .Builder()
        .code(code)
        .language(language)
        .theme(if (isDark) SyntaxThemes.darcula() else SyntaxThemes.atom())
        .build()
        .getHighlights()
        .forEach { highlight ->
            when (highlight) {
                is ColorHighlight -> colors.fill(highlight.rgb, highlight.location.start, highlight.location.end.coerceAtMost(code.length))
                is BoldHighlight -> bold.fill(true, highlight.location.start, highlight.location.end.coerceAtMost(code.length))
            }
        }
    return buildList {
        var start = 0
        for (end in 1..code.length) {
            if (end < code.length && colors[end] == colors[start] && bold[end] == bold[start]) continue
            add(CodeRun(code.substring(start, end), colors[start]?.let { Color("#" + it.toString(16).padStart(6, '0')) }, bold[start]))
            start = end
        }
    }
}

@Composable
private fun Table(
    document: Document,
    node: ASTNode,
    modifier: Modifier,
) {
    val rows = node.children.filter { it.type == GFMElementTypes.HEADER || it.type == GFMElementTypes.ROW }
    val columns = rows.firstOrNull()?.children?.count { it.type == GFMTokenTypes.CELL } ?: return
    Div(modifier.classNames("table").tabIndex(0).toAttrs()) {
        TagElement<HTMLElement>("table", Modifier.width(max(100.percent, (columns * 160).px)).toAttrs()) {
            rows.forEach { row ->
                val header = row.type == GFMElementTypes.HEADER
                TagElement<HTMLElement>("tr", null) {
                    row.children.filter { it.type == GFMTokenTypes.CELL }.take(columns).forEach { cell ->
                        TagElement<HTMLElement>(if (header) "th" else "td", Modifier.classNames(TextRole.Reading.cssClass).toAttrs()) {
                            Inline(document, cell.children.trimSpaces())
                        }
                    }
                }
            }
        }
    }
}

private fun List<ASTNode>.trimSpaces() =
    dropWhile { it.type == MarkdownTokenTypes.WHITE_SPACE }.dropLastWhile { it.type == MarkdownTokenTypes.WHITE_SPACE }

/** The signs that come as they are written. */
private val plainTokens =
    setOf(
        MarkdownTokenTypes.TEXT,
        MarkdownTokenTypes.SINGLE_QUOTE,
        MarkdownTokenTypes.DOUBLE_QUOTE,
        MarkdownTokenTypes.LPAREN,
        MarkdownTokenTypes.RPAREN,
        MarkdownTokenTypes.LBRACKET,
        MarkdownTokenTypes.RBRACKET,
        MarkdownTokenTypes.LT,
        MarkdownTokenTypes.GT,
        MarkdownTokenTypes.COLON,
        MarkdownTokenTypes.EXCLAMATION_MARK,
        MarkdownTokenTypes.BACKTICK,
        GFMTokenTypes.DOLLAR,
        GFMTokenTypes.TILDE,
        GFMElementTypes.INLINE_MATH,
        GFMElementTypes.BLOCK_MATH,
    )

@Composable
private fun Inline(
    document: Document,
    nodes: List<ASTNode>,
) {
    nodes.forEachIndexed { index, node ->
        when (node.type) {
            MarkdownElementTypes.PARAGRAPH -> Inline(document, node.children)

            MarkdownElementTypes.IMAGE -> Picture(document, node)

            // The marks around the text are nodes too
            MarkdownElementTypes.EMPH -> TagElement<HTMLElement>("em", null) { Inline(document, node.children.inner(MarkdownTokenTypes.EMPH)) }

            MarkdownElementTypes.STRONG -> TagElement<HTMLElement>("strong", null) { Inline(document, node.children.inner(MarkdownTokenTypes.EMPH)) }

            GFMElementTypes.STRIKETHROUGH -> TagElement<HTMLElement>("s", null) { Inline(document, node.children.inner(GFMTokenTypes.TILDE)) }

            MarkdownElementTypes.CODE_SPAN ->
                Code { Text(" " + node.getTextInNode(document.content).trim('`').trim() + " ") }

            MarkdownElementTypes.AUTOLINK, GFMTokenTypes.GFM_AUTOLINK -> {
                val address = document.textOf(node).removeSurrounding("<", ">")
                MarkdownLink(document, if ("://" in address) address else "https://$address") { Text(address) }
            }

            MarkdownTokenTypes.EMAIL_AUTOLINK -> document.textOf(node).let { MarkdownLink(document, "mailto:$it") { Text(it) } }

            MarkdownElementTypes.INLINE_LINK -> {
                val text = node.findChildOfType(MarkdownElementTypes.LINK_TEXT)?.children.orEmpty().inside()
                val address = node.findChildOfType(MarkdownElementTypes.LINK_DESTINATION)?.let(document::textOf).orEmpty()
                MarkdownLink(document, address.removeSurrounding("<", ">")) { Inline(document, text) }
            }

            MarkdownElementTypes.FULL_REFERENCE_LINK, MarkdownElementTypes.SHORT_REFERENCE_LINK -> {
                val label = node.findChildOfType(MarkdownElementTypes.LINK_LABEL)
                val address = label?.let { document.references.getLinkInfo(it.getTextInNode(document.content)) }?.destination?.toString()
                if (address == null) {
                    Inline(document, node.children.flatMap { it.children })
                } else {
                    MarkdownLink(document, address) { Inline(document, (node.findChildOfType(MarkdownElementTypes.LINK_TEXT) ?: label).children.inside()) }
                }
            }

            GFMElementTypes.HIGHLIGHT -> TagElement<HTMLElement>("mark", null) { Inline(document, node.children.drop(2).dropLast(2)) }

            MarkdownTokenTypes.HARD_LINE_BREAK -> Br()

            MarkdownTokenTypes.EOL ->
                if (nodes.getOrNull(index - 1)?.type != MarkdownTokenTypes.HARD_LINE_BREAK) Text(" ")

            MarkdownTokenTypes.WHITE_SPACE -> if (index > 0) Text(" ")

            MarkdownTokenTypes.EMPH -> Text(node.getTextInNode(document.content).toString())

            in plainTokens -> Text(document.textOf(node))

            else -> Unit
        }
    }
}

/** Without the marks at both ends. */
private fun List<ASTNode>.inner(mark: IElementType) = dropWhile { it.type == mark }.dropLastWhile { it.type == mark }

/** Without the brackets. */
private fun List<ASTNode>.inside() = drop(1).dropLast(1)

/** The name GitHub gives to a heading: the tables of contents of the readmes point at it. */
private fun anchorOf(heading: String): String =
    heading
        .trim('#', ' ', '=', '-', '\n')
        .lowercase()
        .filter { it.isLetterOrDigit() || it in " -_" }
        .replace(' ', '-')

private val safeAddress = Regex("^(https?|mailto):", RegexOption.IGNORE_CASE)

@Composable
private fun MarkdownLink(
    document: Document,
    address: String,
    content: @Composable () -> Unit,
) {
    if (address.startsWith("#")) {
        A(address) { content() }
        return
    }
    if (!safeAddress.containsMatchIn(address)) {
        content()
        return
    }
    A(
        address,
        Modifier.toAttrs {
            target(ATarget.Blank)
            attr("rel", "noopener")
            onClick { event -> if (!event.ctrlKey && !event.metaKey && document.onLink?.invoke(address) == true) event.preventDefault() }
        },
    ) { content() }
}

/** In its line as a badge, or on its own when it is higher than a line and a half. */
@Composable
private fun Picture(
    document: Document,
    node: ASTNode,
) {
    val link = node.children.firstOrNull { it.type == MarkdownElementTypes.INLINE_LINK || it.type in referenceLinks } ?: return
    val address =
        if (link.type == MarkdownElementTypes.INLINE_LINK) {
            link.findChildOfType(MarkdownElementTypes.LINK_DESTINATION)?.let(document::textOf)?.removeSurrounding("<", ">")
        } else {
            link.findChildOfType(MarkdownElementTypes.LINK_LABEL)?.let { document.references.getLinkInfo(it.getTextInNode(document.content)) }?.destination?.toString()
        } ?: return
    if (!address.startsWith("http") && !address.startsWith("data:image/")) return
    val text = link.findChildOfType(MarkdownElementTypes.LINK_TEXT)?.children.orEmpty().inside().joinToString("", transform = document::textOf)
    var isBlock by remember(address) { mutableStateOf(false) }
    Img(rawFile(address), text) {
        attr("loading", "lazy")
        attr("decoding", "async")
        if (isBlock) classes("block")
        // The app draws a vector picture at the width of its column
        if (isBlock && address.substringBefore('?').endsWith(".svg", ignoreCase = true)) classes("vector")
        addEventListener("load") { event -> isBlock = (event.target as HTMLImageElement).naturalHeight > 36 }
        addEventListener("error") { event -> (event.target as HTMLElement).style.display = "none" }
    }
}

private val referenceLinks = setOf(MarkdownElementTypes.FULL_REFERENCE_LINK, MarkdownElementTypes.SHORT_REFERENCE_LINK)

/** A picture on its GitHub page: the file itself. */
private fun rawFile(address: String): String =
    if (address.startsWith("https://github.com/")) address.replace("/blob/", "/raw/") else address

private val htmlSigns = mapOf("&lt;" to "<", "&gt;" to ">", "&quot;" to "\"", "&amp;" to "&")
private val htmlSign = Regex(htmlSigns.keys.joinToString("|"))

/** The parser leaves the signs of HTML escaped: this is text. */
private fun unescape(text: String): String =
    EntityConverter.replaceEntities(text, processEntities = true, processEscapes = true).replace(htmlSign) { htmlSigns.getValue(it.value) }

val MarkdownStyle =
    CssStyle {
        base { Modifier.minWidth(0.px).overflowWrap(OverflowWrap.Anywhere) }
        cssRule(" :is(h2, h3, h4, h5, h6, p, blockquote, pre, ul, ol)") { Modifier.margin(0.px) }
        cssRule(" :is(h2, h3, h4, h5, h6)") { Modifier.scrollMargin(top = 80.px) }
        // Material never uppercases, and the font of the Manga titles is drawn for capitals
        manga(" :is(h2, h3)") {
            Modifier
                .fontFamily("var(--font-body)")
                .fontWeight(FontWeight.Bold)
                .letterSpacing(0.px)
                .textTransform(TextTransform.None)
        }
        cssRule(" p") { Modifier.color(Color.currentColor) }
        cssRule(" :is(em)") { Modifier.fontStyle(FontStyle.Italic) }
        cssRule(" :is(strong)") { Modifier.fontWeight(FontWeight.Bold) }
        cssRule(" a") { Modifier.color(Palette.Primary.value()).textDecorationLine(TextDecorationLine.Underline) }
        cssRule(" :not(pre) > code") {
            Modifier
                .fontFamily("ui-monospace", "Menlo", "monospace")
                .fontSize(14.px)
                .whiteSpace(WhiteSpace.PreWrap)
                .color(Palette.OnSurfaceVariant.value())
                .backgroundColor(Palette.SurfaceContainerHigh.value())
        }
        cssRule(" :is(ul, ol)") { Modifier.listStyle(ListStyleType.None).padding(topBottom = 4.px, leftRight = 0.px) }
        cssRule(" li") { Modifier.display(DisplayStyle.Flex).padding(topBottom = 4.px) }
        cssRule(" li > span") { Modifier.flexShrink(0).whiteSpace(WhiteSpace.Pre) }
        cssRule(" li > div") { Modifier.flex(1, 1, 0.px).minWidth(0.px) }
        cssRule(" li :is(ul, ol)") { Modifier.padding { left(8.px) } }
        cssRule(" li > input") { Modifier.size(18.px).margin(top = 3.px, right = 8.px).styleModifier { property("accent-color", Palette.Primary.value()) } }
        cssRule(" blockquote") {
            Modifier.position(Position.Relative).padding(topBottom = 4.px, leftRight = 16.px).color(Palette.OnSurfaceVariant.value())
        }
        cssRule(" blockquote::before") {
            Modifier
                .content("")
                .position(Position.Absolute)
                .top(0.px)
                .bottom(0.px)
                .left(3.px)
                .width(2.px)
                .backgroundColor(Color.currentColor)
        }
        cssRule(" pre") {
            Modifier
                .padding(topBottom = 10.px, leftRight = 12.px)
                .overflow { x(Overflow.Auto) }
                .backgroundColor(Material.SurfaceContainerHigh.value())
                .color(Palette.OnSurface.value())
                .styleModifier { property("text-box", "normal") }
        }
        classic(" pre") { Modifier.borderRadius(12.px) }
        cssRule(" .table") { Modifier.overflow { x(Overflow.Auto) }.borderRadius(8.px).backgroundColor(Material.Surface.value()) }
        cssRule(" table") { Modifier.styleModifier { property("table-layout", "fixed"); property("border-collapse", "collapse") } }
        cssRule(" :is(th, td)") {
            Modifier
                .padding(16.px)
                .textAlign(TextAlign.Start)
                .whiteSpace(WhiteSpace.NoWrap)
                .overflow(Overflow.Hidden)
                .textOverflow(TextOverflow.Ellipsis)
        }
        cssRule(" th") { Modifier.fontWeight(FontWeight.Bold) }
        cssRule(" img") { Modifier.maxWidth(100.percent).verticalAlign(VerticalAlign.Middle) }
        cssRule(" img.block") { Modifier.display(DisplayStyle.Block) }
        cssRule(" img.vector") { Modifier.width(100.percent) }
        cssRule(" .alert") { Modifier.padding(topBottom = 10.px, leftRight = 14.px) }
        classic(" .alert") { Modifier.borderRadius(16.px) }
        cssRule(" .alert-title") { Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px) }
        cssRule(" details") { Modifier.backgroundColor(Palette.SurfaceContainerHigh.value()) }
        classic(" details") { Modifier.borderRadius(12.px) }
        cssRule(" summary") {
            Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).padding(topBottom = 10.px, leftRight = 12.px).cursor(Cursor.Pointer)
        }
        cssRule(" details[open] > summary > span") { Modifier.rotate(180.deg) }
    }
