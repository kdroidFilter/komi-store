package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette

/** What failed while a list stays on the screen: over the bottom of it. */
@Composable
fun ErrorBar(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    Div(Modifier.position(Position.Sticky).bottom(0.px).zIndex(5).padding(16.px).toAttrs()) {
        Div(
            surface(SurfaceElevation.Raised)
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(8.px)
                .innerPadding(8, 8)
                .role("alert")
                .toAttrs(),
        ) {
            KomiText(message, Modifier.flex(1, 1, 0.px).margin(left = 8.px))
            KomiButton(onRetry, stringResource(Texts.retry), variant = ButtonVariant.Text, size = ButtonSize.Sm)
            PlainButton(onDismiss, IconButtonStyle.toModifier().size(36.px).color(Palette.OnSurfaceVariant.value()).ariaLabel(stringResource(Texts.dismiss))) {
                KomiIcon(Icons.Filled.Close)
            }
        }
    }
}
