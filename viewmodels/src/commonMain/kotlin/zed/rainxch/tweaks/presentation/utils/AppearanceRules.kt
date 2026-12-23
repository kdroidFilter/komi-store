package zed.rainxch.tweaks.presentation.utils

import zed.rainxch.core.domain.model.appearance.AppPersonality
import zed.rainxch.tweaks.presentation.TweaksState

/** The Classic look's mode; [isDark] is what the settings keep. */
enum class ModeChoice(
    val isDark: Boolean?,
) {
    LIGHT(false),
    DARK(true),
    SYSTEM(null),
}

val TweaksState.modeChoice: ModeChoice get() = ModeChoice.entries.first { it.isDark == isDarkTheme }

val TweaksState.showsAmoledToggle: Boolean
    get() =
        when (selectedPersonality) {
            // AMOLED forces near-black surfaces — only meaningful where a dark surface is
            // actually rendered. Classic Light never applies it (hide); Dark + System keep it.
            AppPersonality.CLASSIC -> isDarkTheme != false

            // Manga's Night paper is inherently pure-black, so there is nothing to toggle.
            AppPersonality.MANGA -> false
        }
