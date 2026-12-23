package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import kotlin.math.roundToInt
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.compactCount
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

/** Five stars, filled up to [rating], by halves. */
@Composable
fun StarRating(
    rating: Double,
    size: Int = 12,
    modifier: Modifier = Modifier,
) {
    Div(Modifier.display(DisplayStyle.Flex).ariaHidden().then(modifier).toAttrs()) {
        for (star in 1..5) {
            val icon =
                when {
                    rating >= star - 0.25 -> Icons.Rounded.Star
                    rating >= star - 0.75 -> Icons.AutoMirrored.Rounded.StarHalf
                    else -> Icons.Rounded.StarBorder
                }
            KomiIcon(icon, Modifier.color((if (rating >= star - 0.75) Palette.Primary else Palette.OnSurfaceVariant).value()), size.px)
        }
    }
}

@Composable
fun CompactRating(
    average: Double,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(5.px).then(modifier).toAttrs()) {
        StarRating(average)
        KomiText(
            stringResource(Texts.reviews_compact_rating, averageText(average), compactCount(count)),
            role = TextRole.Caption,
            color = Palette.OnSurfaceVariant.value(),
            maxLines = 1,
        )
    }
}

/** One decimal, with the language's own mark. */
@Composable
fun averageText(average: Double): String {
    val tenths = (average * 10).roundToInt()
    return stringResource(Texts.reviews_average, tenths / 10, tenths % 10)
}
