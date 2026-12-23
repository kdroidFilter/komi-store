package zed.rainxch.site.theme

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.style.StyleScope
import org.jetbrains.compose.web.css.*

/** A rule of the Classic look, over the ones of the Manga look. */
fun StyleScope.classic(
    suffix: String = "",
    createModifier: () -> Modifier,
) = cssRule(":is([data-personality=classic] *)$suffix", createModifier)

/** A rule of the Manga look only. */
fun StyleScope.manga(
    suffix: String = "",
    createModifier: () -> Modifier,
) = cssRule(":is([data-personality=manga] *)$suffix", createModifier)
