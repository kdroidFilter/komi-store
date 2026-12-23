package zed.rainxch.site.components

import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.functions.clamp
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import org.jetbrains.compose.web.css.*
import zed.rainxch.site.pages.details.ContentWidthShare

/** `constrainedContentWidth`: the middle of the window, as wide as the visitor's settings say. */
val ContentWidthStyle =
    CssStyle.base {
        Modifier
            .position(Position.Relative)
            .maxWidth(clamp(480.px, ContentWidthShare.value(), 1600.px))
            .margin(leftRight = autoLength)
    }
