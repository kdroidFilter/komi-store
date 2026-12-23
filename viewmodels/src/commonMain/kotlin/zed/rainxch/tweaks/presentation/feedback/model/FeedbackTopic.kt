package zed.rainxch.tweaks.presentation.feedback.model
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

enum class FeedbackTopic(
    val label: TextKey,
    val githubLabel: String,
) {
    INSTALL_UPDATE(Texts.feedback_topic_install_update, "area:install"),
    SEARCH_DISCOVERY(Texts.feedback_topic_search, "area:search"),
    REPO_DETAILS(Texts.feedback_topic_details, "area:details"),
    AUTH_ACCOUNT(Texts.feedback_topic_auth, "area:auth"),
    UI_UX(Texts.feedback_topic_ui, "area:ui"),
    TRANSLATION(Texts.feedback_topic_translation, "area:translation"),
    PERFORMANCE(Texts.feedback_topic_performance, "area:performance"),
    OTHER(Texts.feedback_topic_other, "area:other"),
}
