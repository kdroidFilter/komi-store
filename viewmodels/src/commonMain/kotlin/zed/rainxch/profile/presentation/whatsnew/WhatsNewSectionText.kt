package zed.rainxch.profile.presentation.whatsnew

import zed.rainxch.core.domain.model.announcement.WhatsNewSectionType
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

val WhatsNewSectionType.sectionText: TextKey
    get() =
        when (this) {
            WhatsNewSectionType.NEW -> Texts.whats_new_section_new
            WhatsNewSectionType.IMPROVED -> Texts.whats_new_section_improved
            WhatsNewSectionType.FIXED -> Texts.whats_new_section_fixed
            WhatsNewSectionType.HEADS_UP -> Texts.whats_new_section_heads_up
        }
