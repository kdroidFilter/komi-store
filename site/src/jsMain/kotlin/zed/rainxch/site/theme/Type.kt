package zed.rainxch.site.theme

import kotlin.math.roundToInt
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Label

/** The text roles of the app (`KomiTextRole` and `PersonalityType`): each is a CSS class, whose look changes with the personality. */
enum class TextRole(
    internal val manga: TypeStyle,
    internal val classic: TypeStyle,
    internal val heading: Boolean = false,
) {
    Display(display(32, 36, .01), body(800, 32, 40), heading = true),
    DisplayEmphasized(display(32, 36, .01), body(900, 32, 40, -.02), heading = true),
    ScreenTitle(display(24, 28, .01), body(800, 24, 32), heading = true),
    SectionTitle(display(20, 24, .02), body(800, 20, 28), heading = true),
    CardTitle(body(700, 16, 24), body(700, 16, 24)),
    ItemTitle(body(600, 16, 24), body(700, 16, 24)),
    Body(body(400, 14, 20), body(500, 14, 20)),
    Reading(body(400, 16, 24), body(500, 16, 24)),
    Caption(body(400, 12, 16).copy(features = "\"tnum\""), body(500, 12, 16)),
    Mono(TypeStyle("mono", 400, 12, 16), TypeStyle("mono", 400, 12, 16)),
    LabelLarge(body(600, 16, 24, .01), body(700, 16, 24)),
    Label(body(600, 14, 20, .01), body(700, 14, 20)),
    LabelSmall(body(600, 12, 16, .02), body(700, 12, 16)),
    Overline(body(700, 11, 16, .08), body(700, 11, 16, .08)),
    Stamp(display(14, 16, .06), body(700, 12, 16, .01), heading = true),
    Numeral(display(24, 28, .01), body(800, 24, 32)),
    ;

    /** `text-screen-title` */
    val cssClass: String = "text" + name.replace(Regex("[A-Z]")) { "-" + it.value.lowercase() }
}

internal data class TypeStyle(
    val family: String,
    val weight: Int,
    val size: Int,
    val lineHeight: Int,
    val spacing: Double = 0.0,
    val features: String = "normal",
) {
    /** Both fonts of the texts are 1.36 times as high as their size. */
    val overflowsItsLine: Boolean get() = family == "body" && size * 1.36 > lineHeight

    /** Compose never cuts the font for its line height, Material's titles have more than theirs. */
    val drawnLineHeight: Int get() = if (family == "body") maxOf(lineHeight, (size * 1.364).roundToInt()) else lineHeight
}

private fun display(
    size: Int,
    lineHeight: Int,
    spacing: Double,
) = TypeStyle("display", 400, size, lineHeight, spacing)

private fun body(
    weight: Int,
    size: Int,
    lineHeight: Int,
    spacing: Double = 0.0,
) = TypeStyle("body", weight, size, lineHeight, spacing)
