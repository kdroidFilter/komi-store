package zed.rainxch.tweaks.presentation.feedback.model

data class DiagnosticsInfo(
    val appVersion: String,
    val platform: String,
    val osVersion: String,
    val locale: String,
    val installerType: String?,
    val githubUsername: String?,
    val themePalette: String,
    val themeMode: String,
)

/** What goes with a feedback, as it is shown before it is sent. */
fun DiagnosticsInfo.summary(channel: FeedbackChannel): String =
    listOfNotNull(
        "- App: Komi Store v$appVersion",
        "- Platform: $platform $osVersion",
        "- Locale: $locale",
        "- Theme: $themePalette / $themeMode",
        installerType?.let { "- Installer: $it" },
        githubUsername?.takeIf { channel == FeedbackChannel.GITHUB }?.let { "- GitHub user: @$it" },
    ).joinToString("\n")
