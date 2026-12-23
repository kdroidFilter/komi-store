package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic

@CssLayer("component-styles")
val TonalBadgeStyle =
    CssStyle {
        base { Modifier.padding(topBottom = 5.px, leftRight = 10.px).backgroundColor(Palette.PrimaryTint.value()).color(Palette.Primary.value()) }
        classic { Modifier.borderRadius(12.px) }
    }

/** A version, or a state, on the tint of the accent color. */
@Composable
fun TonalBadge(text: String) {
    Div(TonalBadgeStyle.toModifier().toAttrs()) { KomiText(text, role = TextRole.LabelSmall) }
}
