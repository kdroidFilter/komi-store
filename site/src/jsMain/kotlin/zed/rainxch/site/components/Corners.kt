package zed.rainxch.site.components

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import org.jetbrains.compose.web.css.*
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.classic

/** `PersonalityShape.corner` and `cornerSmall`: square in the Manga look. */
@CssLayer("component-styles")
val CornerStyle = CssStyle { classic { Modifier.borderRadius(16.px) } }

@CssLayer("component-styles")
val CornerSmallStyle = CssStyle { classic { Modifier.borderRadius(12.px) } }

/** The thin frame around a value, a choice, a release. */
@CssLayer("component-styles")
val FrameStyle =
    CssStyle {
        base {
            Modifier
                .setVariable(BorderWidth, 1.px)
                .border(1.px, LineStyle.Solid, Palette.Outline.value())
                .innerPadding(10, 14)
                .backgroundColor(Palette.Surface.value())
                .color(Palette.OnSurface.value())
        }
        classic { Modifier.borderRadius(16.px) }
    }
