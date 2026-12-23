package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.site.theme.Palette

/** `KomiHorizontalDivider` */
@Composable
fun Divider(
    thickness: Int = 2,
    color: CSSColorValue = Palette.Divider.value(),
    margin: Int = 0,
    modifier: Modifier = Modifier,
) {
    Div(
        Modifier
            .height(thickness.px)
            .flexShrink(0)
            .margin(topBottom = margin.px)
            .backgroundColor(color)
            .role("separator")
            .then(modifier)
            .toAttrs(),
    )
}
