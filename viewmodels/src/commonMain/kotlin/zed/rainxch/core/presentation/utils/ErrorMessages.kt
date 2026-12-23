package zed.rainxch.core.presentation.utils
import zed.rainxch.core.domain.model.error.RateLimitException
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.texts.getString

suspend fun Throwable.toUserMessage(fallback: TextKey): String =
    userMessageResource(fallback)?.let { getString(it) } ?: message.orEmpty()

fun Throwable.userMessageResource(fallback: TextKey): TextKey? =
    when {
        this is RateLimitException -> Texts.rate_limit_try_again
        message == null -> fallback
        else -> null
    }
