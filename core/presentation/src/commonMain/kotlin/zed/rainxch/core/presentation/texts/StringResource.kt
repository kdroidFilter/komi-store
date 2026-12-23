package zed.rainxch.core.presentation.texts

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import zed.rainxch.githubstore.core.presentation.res.Res
import zed.rainxch.githubstore.core.presentation.res.allStringResources
import org.jetbrains.compose.resources.getString as getResource
import org.jetbrains.compose.resources.stringResource as resource

@OptIn(ExperimentalResourceApi::class)
private val TextKey.resource: StringResource get() = Res.allStringResources.getValue(name)

@Composable
fun stringResource(
    key: TextKey,
    vararg arguments: Any,
): String = resource(key.resource, *arguments)

@Composable
fun stringResource(text: Text): String = resource(text.key.resource, *text.arguments)

/** The translations the apps ship as Compose resources. */
object ComposeTextSource : TextSource {
    override suspend fun text(
        key: TextKey,
        vararg arguments: Any,
    ): String = getResource(key.resource, *arguments)

    override suspend fun file(path: String): ByteArray = Res.readBytes("files/$path")
}
