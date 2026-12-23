package zed.rainxch.tweaks.presentation.feedback.model
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

enum class FeedbackCategory(
    val label: TextKey,
    val githubLabel: String,
) {
    BUG(Texts.feedback_category_bug, "type:bug"),
    FEATURE_REQUEST(Texts.feedback_category_feature, "type:feature"),
    CHANGE_REQUEST(Texts.feedback_category_change, "type:change"),
    OTHER(Texts.feedback_category_other, "type:other"),
}
