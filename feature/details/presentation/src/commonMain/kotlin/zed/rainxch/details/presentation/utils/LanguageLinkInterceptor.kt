package zed.rainxch.details.presentation.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler

@Composable
fun ProvideLanguageLinkInterceptor(
    onTranslate: (String) -> Unit,
    onClearTranslation: (() -> Unit)? = null,
    onOpenInternalMarkdown: ((String) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val defaultUriHandler = LocalUriHandler.current
    val customUriHandler = remember(defaultUriHandler, onTranslate, onClearTranslation, onOpenInternalMarkdown) {
        object : UriHandler {
            override fun openUri(uri: String) {
                for (link in readmeLinks(uri)) {
                    when (link) {
                        ReadmeLink.Original -> onClearTranslation ?: continue
                        is ReadmeLink.Translation -> ({ onTranslate(link.languageCode) })
                        is ReadmeLink.Document -> onOpenInternalMarkdown?.let { open -> { open(link.url) } } ?: continue
                    }()
                    return
                }
                defaultUriHandler.openUri(uri)
            }
        }
    }
    CompositionLocalProvider(
        LocalUriHandler provides customUriHandler,
        content = content,
    )
}
