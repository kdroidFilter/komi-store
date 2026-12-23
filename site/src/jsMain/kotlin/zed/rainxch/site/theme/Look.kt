package zed.rainxch.site.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.coroutines.flow.map
import org.w3c.dom.HTMLElement
import zed.rainxch.core.domain.model.appearance.AccentId
import zed.rainxch.core.domain.model.appearance.AppPersonality
import zed.rainxch.core.domain.model.appearance.MangaPaperId
import zed.rainxch.githubstore.MainState

/** The app's `Personality`: its colors and shapes are in the style sheets, by the attributes [show] sets on the page. */
data class Look(
    val personality: AppPersonality,
    val paper: String,
    val accent: AccentId,
) {
    val isDark = paper in listOf("night", "nord", "dark", "amoled")

    fun show(language: String?) {
        val root = document.documentElement as HTMLElement
        val names = listOf(personality.name, paper, accent.name).map(String::lowercase)
        listOf("personality", "paper", "accent").zip(names).forEach { (name, value) -> root.setAttribute("data-$name", value) }
        root.classList.toggle("silk-dark", isDark)
        root.classList.toggle("silk-light", !isDark)
        language?.let { root.lang = it }
        root.dir = if (language == "ar") "rtl" else "ltr"
        // For the script of the head, which draws the next visit in the same look from its first paint
        localStorage.setItem("look", (names + listOfNotNull(language)).joinToString("|"))
    }

    companion object {
        fun of(
            state: MainState,
            systemDark: Boolean,
        ): Look {
            // The wallpaper is the phone's: a page doesn't know it
            val accent = state.accent.takeUnless { it == AccentId.WALLPAPER } ?: AccentId.CRIMSON
            val paper =
                when (state.personality) {
                    AppPersonality.MANGA -> state.mangaPaper.name.lowercase()

                    AppPersonality.CLASSIC -> {
                        val dark = state.isDarkTheme ?: systemDark
                        if (!dark) "light" else if (state.isAmoledTheme) "amoled" else "dark"
                    }
                }
            return Look(state.personality, paper, accent)
        }

        val Default = Look(AppPersonality.MANGA, MangaPaperId.DAY.name.lowercase(), AccentId.CRIMSON)
    }
}

val LocalLook = compositionLocalOf { Look.Default }

/** True for the Manga look, false for the Classic one. */
@Composable
fun isManga(): Boolean = LocalLook.current.personality == AppPersonality.MANGA
