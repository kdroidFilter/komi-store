package zed.rainxch.repopages.presentation.utils

import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.formatIsoDateOrRaw
import zed.rainxch.repopages.domain.model.AdvisorySeverity
import zed.rainxch.repopages.domain.model.SecurityAdvisory

val AdvisorySeverity.severityText: TextKey
    get() =
        when (this) {
            AdvisorySeverity.CRITICAL -> Texts.repo_pages_severity_critical
            AdvisorySeverity.HIGH -> Texts.repo_pages_severity_high
            AdvisorySeverity.MEDIUM -> Texts.repo_pages_severity_medium
            AdvisorySeverity.LOW -> Texts.repo_pages_severity_low
            AdvisorySeverity.UNKNOWN -> Texts.repo_pages_severity_unknown
        }

/** Its identifier and its date, empty when it has neither. */
val SecurityAdvisory.metaText: String
    get() = listOfNotNull(cveId, publishedAt?.let { formatIsoDateOrRaw(it) }).joinToString(" · ")

/** The color of a label from its [hex], as 0xRRGGBB: grey when it can't be read. */
fun labelRgb(hex: String): Int =
    hex
        .trim()
        .removePrefix("#")
        .takeIf { it.length == 6 }
        ?.toIntOrNull(16) ?: 0x888888
