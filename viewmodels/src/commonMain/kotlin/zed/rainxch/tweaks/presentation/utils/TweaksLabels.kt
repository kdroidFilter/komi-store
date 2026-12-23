package zed.rainxch.tweaks.presentation.utils

import zed.rainxch.core.domain.model.appearance.AccentId
import zed.rainxch.core.domain.model.settings.TranslationProvider
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

/** The accents to choose from, in their order; the wallpaper's comes before them where there is one. */
val AccentOrder = listOf(AccentId.CRIMSON, AccentId.COBALT, AccentId.SUN, AccentId.FROST, AccentId.MONO)

val AccentId.label: TextKey
    get() =
        when (this) {
            AccentId.MONO -> Texts.tweaks_accent_mono
            AccentId.CRIMSON -> Texts.tweaks_accent_crimson
            AccentId.COBALT -> Texts.tweaks_accent_cobalt
            AccentId.SUN -> Texts.tweaks_accent_sun
            AccentId.FROST -> Texts.tweaks_accent_frost
            AccentId.WALLPAPER -> Texts.tweaks_accent_wallpaper
        }

val TranslationProvider.label: TextKey
    get() =
        when (this) {
            TranslationProvider.GOOGLE -> Texts.translation_provider_google
            TranslationProvider.YOUDAO -> Texts.translation_provider_youdao
            TranslationProvider.LIBRE_TRANSLATE -> Texts.translation_provider_libre
            TranslationProvider.DEEPL -> Texts.translation_provider_deepl
            TranslationProvider.MICROSOFT -> Texts.translation_provider_microsoft
        }
