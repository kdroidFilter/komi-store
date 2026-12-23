package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Img
import zed.rainxch.site.theme.classic

@CssLayer("component-styles")
val PictureStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Block).flexShrink(0).objectFit(ObjectFit.Cover) }
        classic { Modifier.borderRadius(12.px) }
    }

/** `GitHubStoreImage`: a picture as it is, where [Avatar] inks it. */
@Composable
fun Picture(
    url: String,
    size: Int,
    modifier: Modifier = Modifier,
) {
    Img(sizedAvatar(url, size), alt = "", attrs = PictureStyle.toModifier().size(size.px).then(modifier).toAttrs())
}
