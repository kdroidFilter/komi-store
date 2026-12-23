package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.MixBlendMode
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.functions.calc
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga

@CssLayer("component-styles")
val AvatarStyle =
    CssStyle {
        base {
            Modifier
                .position(Position.Relative)
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .flexShrink(0)
                .overflow(Overflow.Clip)
                .backgroundColor(Palette.Surface.value())
        }
        cssRule(" > img") { Modifier.size(100.percent).objectFit(ObjectFit.Cover).transition(Transition.of("opacity", 200.ms)) }
        manga(" > img") { Modifier.styleModifier { property("filter", "url(#ink-day)") } }
        cssRule(":is(:root.silk-dark[data-personality=manga] *) > img") { Modifier.styleModifier { property("filter", "url(#ink-night)") } }
        // The halftone, and the frame over the picture
        manga("::after") {
            Modifier
                .content("")
                .cover()
                .border(stroke(2.5), LineStyle.Solid, Palette.Outline.value())
        }
        manga("::before") {
            Modifier
                .content("")
                .cover()
                .zIndex(1)
                .opacity(calc { num(Palette.ScreentoneOpacity.value()) + num(0.06) })
                .mixBlendMode(MixBlendMode.Multiply)
                .dots(Palette.OnSurface.value(), 1.1, 4.0, unit = "1px")
        }
        classic { Modifier.borderRadius(14.px).backgroundColor(Palette.SurfaceVariant.value()) }
        manga(".round") { Modifier.borderRadius(50.percent) }
        manga(".round::after") { Modifier.borderRadius(50.percent) }
        classic(".round") { Modifier.borderRadius(50.percent) }
    }

/** A repository's or a person's picture, inked in the Manga look; the first letters of [name] without one. */
@Composable
fun Avatar(
    url: String?,
    name: String,
    size: Int,
    modifier: Modifier = Modifier,
    round: Boolean = false,
) {
    val manga = isManga()
    var failed by remember(url) { mutableStateOf(false) }
    Div(AvatarStyle.toModifier().size(size.px).thenIf(round) { Modifier.classNames("round") }.then(modifier).toAttrs()) {
        if (!url.isNullOrBlank() && !failed) {
            Img(
                src = sizedAvatar(url, size),
                alt = "",
                attrs = {
                    attr("loading", "lazy")
                    attr("decoding", "async")
                    addEventListener("error") { failed = true }
                },
            )
        } else {
            val letters = size * if (manga) 0.46 else 0.42
            KomiText(
                name.take(2).uppercase(),
                Modifier.fontSize(letters.px).lineHeight(letters.px),
                role = TextRole.Display,
                maxLines = 1,
            )
        }
    }
}

/** GitHub cuts its avatars to the size asked: twice the one drawn, for the dense screens. */
internal fun sizedAvatar(
    url: String,
    size: Int,
): String =
    when {
        "avatars.githubusercontent.com" !in url || "s=" in url -> url
        "?" in url -> "$url&s=${size * 2}"
        else -> "$url?s=${size * 2}"
    }
