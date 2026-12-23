package zed.rainxch.auth.presentation.mapper
import zed.rainxch.auth.domain.repository.AuthException
import zed.rainxch.auth.domain.repository.PatRejectedException
import zed.rainxch.auth.domain.repository.RejectedKind
import zed.rainxch.auth.presentation.model.AuthError
import zed.rainxch.auth.presentation.model.PatError
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

fun Throwable.toAuthError(): AuthError =
    when (this) {
        is AuthException.Unreachable -> AuthError.Unreachable
        is AuthException.RateLimited -> AuthError.RateLimited
        is AuthException.Denied -> AuthError.Denied
        is AuthException.CodeExpired -> AuthError.CodeExpired
        else -> AuthError.Unknown
    }

fun Throwable.toPatError(): PatError =
    when (this) {
        is IllegalArgumentException -> {
            PatError.InvalidFormat
        }

        is PatRejectedException -> {
            when (kind) {
                is RejectedKind.BadCredentials -> PatError.BadCredentials
                is RejectedKind.InsufficientScope -> PatError.InsufficientScope
                is RejectedKind.Other -> PatError.Generic
            }
        }

        else -> {
            PatError.Generic
        }
    }

fun AuthError.titleRes(): TextKey =
    when (this) {
        AuthError.Unreachable -> Texts.auth_error_unreachable
        AuthError.RateLimited -> Texts.auth_error_rate_limited
        AuthError.Denied -> Texts.auth_error_denied
        AuthError.CodeExpired -> Texts.auth_error_code_expired
        AuthError.BrowserUnavailable -> Texts.auth_error_browser
        AuthError.Unknown -> Texts.error_unknown
    }

fun AuthError.hintRes(): TextKey =
    when (this) {
        AuthError.Unreachable -> Texts.auth_hint_check_connection
        AuthError.RateLimited -> Texts.auth_hint_wait
        AuthError.Denied -> Texts.auth_hint_denied
        AuthError.CodeExpired -> Texts.auth_hint_try_again
        AuthError.BrowserUnavailable -> Texts.auth_hint_other_method
        AuthError.Unknown -> Texts.auth_hint_try_again
    }

fun PatError.messageRes(): TextKey =
    when (this) {
        PatError.Empty -> Texts.pat_error_empty
        PatError.InvalidFormat -> Texts.pat_error_invalid_format
        PatError.BadCredentials -> Texts.pat_error_bad_credentials
        PatError.InsufficientScope -> Texts.pat_error_insufficient_scope
        PatError.Generic -> Texts.pat_error_generic
    }
