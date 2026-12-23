package zed.rainxch.details.presentation.model

import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

enum class DetailsErrorKind(
    val title: TextKey,
    val subtitle: TextKey,
) {
    OFFLINE(Texts.error_state_title_offline, Texts.error_state_subtitle_offline),
    RATE_LIMIT(Texts.error_state_title_rate_limit, Texts.error_state_subtitle_rate_limit),
    NOT_FOUND(Texts.error_state_title_not_found, Texts.error_state_subtitle_not_found),
    GENERIC(Texts.error_state_title_generic, Texts.error_state_subtitle_generic),
    ;

    companion object {
        private val rateLimit = listOf("rate limit", "retry in", "429")
        private val notFound = listOf("404", "not found")
        private val offline =
            listOf("unable to resolve host", "unknownhost", "connection refused", "network is unreachable", "timeout", "offline")

        fun of(message: String): DetailsErrorKind {
            val lower = message.lowercase()
            return when {
                rateLimit.any { it in lower } -> RATE_LIMIT
                notFound.any { it in lower } -> NOT_FOUND
                offline.any { it in lower } -> OFFLINE
                else -> GENERIC
            }
        }
    }
}
