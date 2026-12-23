package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded

@CssLayer("component-styles")
val FavoriteToggleStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Grid)
                .placeItems(AlignItems.Center, JustifyItems.Center)
                .flexShrink(0)
                .size(38.px)
                .color(Palette.OnSurfaceVariant.value())
                .backgroundColor(Palette.SurfaceContainerHigh.value())
        }
        cssRule("[aria-pressed=true]") { Modifier.color(Palette.Error.value()).backgroundColor(Palette.Error.value().faded(45)) }
        cssRule("[aria-pressed=true].soft") { Modifier.backgroundColor(Palette.ErrorTint.value()) }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
fun FavoriteToggle(
    favorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    soft: Boolean = false,
) {
    val label = stringResource(if (favorite) Texts.remove_from_favourites else Texts.add_to_favourites)
    Tooltip(label, modifier.flexShrink(0)) {
        PlainButton(
            onClick,
            FavoriteToggleStyle
                .toModifier()
                .thenIf(soft) { Modifier.classNames("soft") }
                .then(RippleStyle.toModifier())
                .then(HoverVeilStyle.toModifier())
                .ariaLabel(label)
                .ariaPressed(favorite),
        ) { KomiIcon(if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, size = 18.px) }
    }
}
