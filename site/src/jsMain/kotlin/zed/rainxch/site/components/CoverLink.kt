package zed.rainxch.site.components

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import org.jetbrains.compose.web.css.*
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.manga

/** On the link of a card: the whole card answers to it. What has an action of its own in the card stays above, `over`. */
@CssLayer("component-styles")
val CoverLinkStyle =
    CssStyle {
        cssRule("::after") { Modifier.content("").cover().zIndex(1) }
        manga("::after") { Modifier.cover((-3).px) }
        cssRule(":focus-visible") { Modifier.outline(0.px, LineStyle.None, Colors.Transparent) }
        cssRule(":focus-visible::after") { Modifier.outline(3.px, LineStyle.Solid, Palette.Primary.value()).outlineOffset(3.px) }
    }

val OverCoverLink = Modifier.position(Position.Relative).zIndex(2)
