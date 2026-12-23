package zed.rainxch.reviews.presentation.utils
import zed.rainxch.core.domain.model.reviews.ReviewError
import zed.rainxch.core.domain.model.reviews.ReviewException
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

fun Throwable.reviewMessage(): TextKey =
    when ((this as? ReviewException)?.kind) {
        ReviewError.AUTH_REQUIRED, ReviewError.AUTH_INVALID -> Texts.reviews_error_sign_in
        ReviewError.ACCOUNT_TOO_NEW -> Texts.reviews_cannot_account_too_new
        ReviewError.OWN_REPO -> Texts.reviews_cannot_own_repo
        ReviewError.OWN_REVIEW -> Texts.reviews_error_own_review
        ReviewError.BANNED -> Texts.reviews_cannot_banned
        ReviewError.NOT_MAINTAINER -> Texts.reviews_error_not_maintainer
        ReviewError.NOT_MODERATOR -> Texts.reviews_error_not_moderator
        ReviewError.RATE_LIMITED -> Texts.reviews_error_rate_limited
        ReviewError.UNAVAILABLE -> Texts.reviews_unavailable
        ReviewError.NETWORK -> Texts.reviews_error_network
        ReviewError.INVALID_INPUT, ReviewError.REPO_NOT_FOUND, ReviewError.REVIEW_NOT_FOUND, null -> Texts.reviews_error_generic
    }

// The backend answers 404 for every review route while REVIEWS_ENABLED is off, and is optional by design.
fun Throwable.isReviewsUnavailable(): Boolean =
    (this as? ReviewException)?.kind == ReviewError.UNAVAILABLE ||
        (this as? ReviewException)?.kind == ReviewError.NETWORK
