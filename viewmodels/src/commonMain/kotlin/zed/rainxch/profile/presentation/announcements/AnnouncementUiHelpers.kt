package zed.rainxch.profile.presentation.announcements
import zed.rainxch.core.domain.model.announcement.AnnouncementCategory
import zed.rainxch.core.domain.model.announcement.AnnouncementSeverity
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

fun categoryLabel(category: AnnouncementCategory): TextKey =
    when (category) {
        AnnouncementCategory.NEWS -> Texts.announcements_category_news
        AnnouncementCategory.PRIVACY -> Texts.announcements_category_privacy
        AnnouncementCategory.SURVEY -> Texts.announcements_category_survey
        AnnouncementCategory.SECURITY -> Texts.announcements_category_security
        AnnouncementCategory.STATUS -> Texts.announcements_category_status
    }

fun severityLabel(severity: AnnouncementSeverity): TextKey =
    when (severity) {
        AnnouncementSeverity.INFO -> Texts.announcements_severity_info
        AnnouncementSeverity.IMPORTANT -> Texts.announcements_severity_important
        AnnouncementSeverity.CRITICAL -> Texts.announcements_severity_critical
    }
