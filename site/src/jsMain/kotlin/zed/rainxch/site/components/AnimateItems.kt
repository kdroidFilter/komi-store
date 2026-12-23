package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.modifiers.classNames
import com.varabyte.kobweb.silk.style.selectors.after
import com.varabyte.kobweb.silk.style.selectors.before
import kotlin.js.json
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.ElementScope
import org.w3c.dom.HTMLElement
import org.w3c.dom.MutationObserver
import org.w3c.dom.MutationObserverInit
import org.w3c.dom.asList
import zed.rainxch.site.theme.Spring

private const val ITEM = "animate-item"
private val PlacementSpring = Spring(400.0)

/** Marks what [AnimateItems] moves: `Modifier.animateItem()`. */
fun Modifier.animateItem() = classNames(ITEM)

/** In a list: when its content changes, the marked items slide to their new place instead of jumping there. */
@Composable
fun ElementScope<HTMLElement>.AnimateItems() {
    DisposableEffect(Unit) {
        val list = scopeElement
        // Null until a frame showed the list: a grid places its cards after they are added, and nothing slides from there
        var places: Map<HTMLElement, Pair<Int, Int>>? = null
        val changes =
            MutationObserver { _, _ ->
                val before = places ?: return@MutationObserver
                val now = list.places()
                places = now
                if (!window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
                    now.forEach { (item, place) -> before[item]?.let { item.slideFrom(it, place) } }
                }
            }
        // Built with its constructor, it carries nulls the browser refuses
        changes.observe(list, json("childList" to true, "subtree" to true).unsafeCast<MutationObserverInit>())
        // A window or a picture that changes size moves them at once
        val sizes = NativeResizeObserver { places = list.places() }
        sizes.observe(list)
        onDispose {
            changes.disconnect()
            sizes.disconnect()
        }
    }
}

private fun HTMLElement.places(): Map<HTMLElement, Pair<Int, Int>> =
    getElementsByClassName(ITEM).asList().associate { item ->
        item as HTMLElement
        item to (item.offsetLeft to item.offsetTop)
    }

private fun HTMLElement.slideFrom(
    before: Pair<Int, Int>,
    after: Pair<Int, Int>,
) {
    if (before == after) return
    // Added to a slide not finished yet, which goes on
    asDynamic().animate(
        arrayOf(json("translate" to "${before.first - after.first}px ${before.second - after.second}px"), json("translate" to "0px 0px")),
        json("fill" to "backwards", "duration" to PlacementSpring.milliseconds, "easing" to PlacementSpring.easing.toString(), "composite" to "add"),
    )
}
