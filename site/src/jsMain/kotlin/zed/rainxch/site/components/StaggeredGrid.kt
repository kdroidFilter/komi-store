package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.math.ceil
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import zed.rainxch.core.presentation.layout.gridColumnCount
import zed.rainxch.site.theme.Spring

/** The browser's own: Kobweb's reads a property that Safari lacks. */
@JsName("ResizeObserver")
external class NativeResizeObserver(
    callback: () -> Unit,
) {
    fun observe(element: Element)

    fun disconnect()
}


val StaggeredGridStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Grid).styleModifier { property("grid-auto-rows", "1px") } }
        cssRule(" > *") { Modifier.minWidth(0.px).alignSelf(AlignSelf.Start) }
    }

val CardInKeyframes = Keyframes { from { Modifier.opacity(0) } }
private val AppearSpring = Spring(400.0)

/**
 * `LazyVerticalStaggeredGrid`: each card under the shortest column, in the order of the list, which the keyboard and
 * the screen readers follow. The rows are one pixel high, and a card spans as many as it measures.
 * As many columns as [minCardWidth] allows (`StaggeredGridCells.Adaptive`), or as [maxCardWidth] asks.
 */
@Composable
fun <T> StaggeredGrid(
    items: List<T>,
    maxCardWidth: Int = Int.MAX_VALUE,
    id: (T) -> Any,
    minCardWidth: Int? = null,
    spacing: Int = 10,
    card: @Composable (index: Int, item: T) -> Unit,
) {
    var grid by remember { mutableStateOf<HTMLElement?>(null) }
    // What is there when the page opens is there at once; what comes later fades in
    var opened by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { opened = true }

    Div(
        StaggeredGridStyle.toModifier().columnGap(spacing.px).toAttrs {
            ref {
                grid = it
                onDispose { grid = null }
            }
        },
    ) {
        AnimateItems()
        items.forEachIndexed { index, item ->
            key(id(item)) {
                val appears = remember { opened }
                Div(
                    Modifier
                        .animateItem()
                        .thenIf(appears) { Modifier.animation(CardInKeyframes.toAnimation(AppearSpring.duration, AppearSpring.animationEasing)) }
                        .toAttrs(),
                ) { card(index, item) }
            }
        }
    }
    DisposableEffect(grid, items, maxCardWidth, minCardWidth) {
        val element = grid ?: return@DisposableEffect onDispose { }
        val place = {
            val width = element.clientWidth
            element.place(
                if (minCardWidth != null) {
                    ((width + spacing) / (minCardWidth + spacing)).coerceAtLeast(1)
                } else {
                    gridColumnCount((width + 2 * 12).toFloat(), maxCardWidth.toFloat(), spacing.toFloat())
                },
                spacing,
            )
        }
        place()
        val observer = NativeResizeObserver(place)
        observer.observe(element)
        element.cards().forEach(observer::observe)
        onDispose { observer.disconnect() }
    }
}

private fun HTMLElement.cards(): List<HTMLElement> = List(children.length) { children.item(it) as HTMLElement }

private fun HTMLElement.place(
    columns: Int,
    spacing: Int,
) {
    style.setProperty("grid-template-columns", "repeat($columns, minmax(0, 1fr))")
    val ends = IntArray(columns) { 1 }
    // All the heights are read before the first write
    val heights = cards().map { ceil(it.getBoundingClientRect().height + spacing).toInt() }
    cards().forEachIndexed { index, card ->
        val column = ends.indices.minBy { ends[it] }
        card.style.setProperty("grid-area", "${ends[column]} / ${column + 1} / span ${heights[index]}")
        ends[column] += heights[index]
    }
}
