package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.functions.min
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import kotlin.math.floor
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.TagElement
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import zed.rainxch.site.theme.TextRole

/** A text on one line, which shrinks down to [min] px to stay whole: `TextAutoSize.StepBased`. */
@Composable
fun FitText(
    text: String,
    role: TextRole,
    min: Int,
    modifier: Modifier = Modifier,
    tag: String = "div",
) {
    TagElement<HTMLElement>(
        tag,
        Modifier.classNames(role.cssClass).lines(1).then(modifier).toAttrs {
            ref { element ->
                val fit = { element.fit(min) }
                fit()
                val observer = NativeResizeObserver(fit)
                observer.observe(element)
                onDispose { observer.disconnect() }
            }
        },
    ) { Text(text) }
}

private fun HTMLElement.fit(min: Int) {
    style.fontSize = ""
    val max = window.getComputedStyle(this).fontSize.removeSuffix("px").toDouble()
    // The app goes by quarters
    if (scrollWidth > clientWidth) style.fontSize = "${(floor(max * clientWidth / scrollWidth * 4) / 4).coerceAtLeast(min.toDouble())}px"
}
