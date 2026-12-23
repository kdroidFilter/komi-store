package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Span
import zed.rainxch.site.theme.Palette

/** The slanted stamp before a headline. */
@Composable
fun InkMarker(
    width: Int,
    height: Int,
    slant: Double = height * 0.21,
    border: Int = 2,
) {
    Span(
        Modifier
            .display(DisplayStyle.Block)
            .size(width.px, height.px)
            .flexShrink(0)
            .ariaHidden()
            .toAttrs {
                ref { element ->
                    element.innerHTML = """<svg viewBox="0 0 $width $height" width="100%" height="100%" style="display:block"><g clip-path="path('M$slant 0H${width}L${width - slant} ${height}H0Z')">""" +
                        """<path d="M$slant 0H${width}L${width - slant} ${height}H0Z" fill="${Palette.Primary.value()}" stroke="${Palette.Outline.value()}" stroke-width="${border * 2}"/></g></svg>"""
                    onDispose { }
                }
            },
    )
}
