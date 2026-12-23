package zed.rainxch.site.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.scheme.DynamicScheme
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.score.Score
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.Isolation
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.js.Promise
import kotlinx.browser.document
import kotlinx.coroutines.await
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HIGH
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.Image
import org.w3c.dom.ImageSmoothingQuality
import zed.rainxch.core.domain.model.appearance.AccentId
import zed.rainxch.core.domain.model.appearance.AppPersonality
import zed.rainxch.core.domain.model.system.Platform
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.surface

/** The app never looks at more of an icon: `ICON_SEED_SIZE`. */
private const val SEED_SIZE = 96

/**
 * `KomiSeededTheme`: in the Classic look, [content] takes its colors from the picture at [imageUrl]. The Manga look
 * keeps its paper, and the Mono accent stays gray.
 */
@Composable
fun SeededTheme(
    imageUrl: String?,
    content: @Composable () -> Unit,
) {
    val look = LocalLook.current
    val seeded = look.personality == AppPersonality.CLASSIC && look.accent != AccentId.MONO
    var seed by remember(imageUrl) { mutableStateOf<Int?>(null) }
    if (seeded) LaunchedEffect(imageUrl) { seed = imageUrl?.let { seedOf(it) } }
    val colors = remember(seed, look) { seed?.takeIf { seeded }?.let { schemeOf(it, look.isDark, look.paper == "amoled") } }
    Div(SeededStyle.toModifier().then(colors ?: Modifier).toAttrs()) { content() }
}

val SeededStyle =
    CssStyle.base {
        Modifier.isolation(Isolation.Isolate).minHeight(100.vh).backgroundColor(Palette.Background.value()).color(Palette.OnBackground.value())
    }

private suspend fun seedOf(url: String): Int? {
    val image = Image()
    image.crossOrigin = "anonymous"
    image.src = url
    try {
        image.asDynamic().decode().unsafeCast<Promise<Unit>>().await()
    } catch (_: Throwable) {
        return null // Another forge may refuse its pictures to a script
    }
    val canvas = document.createElement("canvas") as HTMLCanvasElement
    canvas.width = SEED_SIZE
    canvas.height = SEED_SIZE
    val context = canvas.getContext("2d") as CanvasRenderingContext2D
    context.imageSmoothingQuality = ImageSmoothingQuality.HIGH
    context.drawImage(image, 0.0, 0.0, SEED_SIZE.toDouble(), SEED_SIZE.toDouble())
    val bytes = context.getImageData(0.0, 0.0, SEED_SIZE.toDouble(), SEED_SIZE.toDouble()).data.unsafeCast<IntArray>()
    val pixels = IntArray(SEED_SIZE * SEED_SIZE) { (bytes[4 * it + 3] shl 24) or (bytes[4 * it] shl 16) or (bytes[4 * it + 1] shl 8) or bytes[4 * it + 2] }
    return Score.score(QuantizerCelebi.quantize(pixels, 128), desired = 1, fallbackColorArgb = null, filter = true).firstOrNull()
}

private fun schemeOf(
    seed: Int,
    dark: Boolean,
    amoled: Boolean,
): Modifier {
    val scheme = SchemeTonalSpot(Hct.fromInt(seed), dark, 0.0, ColorSpec.SpecVersion.SPEC_2025, DynamicScheme.Platform.PHONE)
    val black = 0xFF000000.toInt()
    val background = if (amoled) black else scheme.background
    return with(scheme) {
        Modifier
            .set(Palette.Primary, primary)
            .set(Palette.OnPrimary, onPrimary)
            .set(Palette.PrimaryContainer, primaryContainer)
            .set(Palette.OnPrimaryContainer, onPrimaryContainer)
            .set(Palette.PrimaryTint, primary, 0.12)
            .set(Palette.OnPrimaryTint, onPrimary, 0.2)
            .set(Palette.Background, background)
            .set(Palette.OnBackground, onBackground)
            // Material calls the fill of the cards surfaceContainerLow
            .set(Palette.Surface, surfaceContainerLow)
            .set(Palette.OnSurface, onSurface)
            .set(Palette.SurfaceVariant, surfaceVariant)
            .set(Palette.OnSurfaceVariant, onSurfaceVariant)
            .set(Palette.SurfaceContainer, surfaceContainer)
            .set(Palette.SurfaceContainerHigh, surfaceContainerHigh)
            .set(Palette.Outline, outline)
            .set(Palette.OutlineVariant, outlineVariant)
            .set(Palette.Divider, outlineVariant)
            .set(Palette.Error, error)
            .set(Palette.OnError, onError)
            .set(Palette.ErrorTint, error, 0.12)
            .set(Palette.DisabledContent, onSurface, 0.38)
            .set(Palette.DisabledContainer, onSurface, 0.12)
            .set(Material.Primary, primary)
            .set(Material.PrimaryContainer, primaryContainer)
            .set(Material.OnPrimaryContainer, onPrimaryContainer)
            .set(Material.Secondary, secondary)
            .set(Material.SecondaryContainer, secondaryContainer)
            .set(Material.OnSecondaryContainer, onSecondaryContainer)
            .set(Material.Tertiary, tertiary)
            .set(Material.TertiaryContainer, tertiaryContainer)
            .set(Material.OnTertiaryContainer, onTertiaryContainer)
            .set(Material.Error, error)
            .set(Material.ErrorContainer, errorContainer)
            .set(Material.OnErrorContainer, onErrorContainer)
            .set(Material.Surface, if (amoled) black else surface)
            .set(Material.SurfaceContainerHigh, surfaceContainerHigh)
            .set(Material.SurfaceContainerHighest, surfaceContainerHighest)
            .set(Material.InverseSurface, inverseSurface)
            .set(Material.InverseOnSurface, inverseOnSurface)
            .set(Material.InversePrimary, inversePrimary)
    }
}

private fun Modifier.set(
    variable: StyleVariable.PropertyValue<CSSColorValue>,
    argb: Int,
    opacity: Double = 1.0,
): Modifier = setVariable(variable, rgba(argb shr 16 and 0xFF, argb shr 8 and 0xFF, argb and 0xFF, opacity))
