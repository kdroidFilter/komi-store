package zed.rainxch.site.components

import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import org.jetbrains.compose.web.css.*

// Kobweb has modifiers for a few ARIA attributes only
fun Modifier.ariaPressed(value: Boolean): Modifier = attrsModifier { attr("aria-pressed", value.toString()) }

fun Modifier.ariaSelected(value: Boolean): Modifier = attrsModifier { attr("aria-selected", value.toString()) }

fun Modifier.ariaExpanded(value: Boolean): Modifier = attrsModifier { attr("aria-expanded", value.toString()) }

/** Covers its parent. */
fun Modifier.cover(outset: CSSLengthNumericValue = 0.px): Modifier = styleModifier { property("inset", outset) }.position(Position.Absolute)
