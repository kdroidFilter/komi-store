package zed.rainxch.details.presentation.utils

import zed.rainxch.details.presentation.model.SupportedLanguages

/** Where a link of a readme leads when it stays in the app. */
sealed interface ReadmeLink {
    /** The readme itself, without its translation. */
    data object Original : ReadmeLink

    data class Translation(
        val languageCode: String,
    ) : ReadmeLink

    data class Document(
        val url: String,
    ) : ReadmeLink
}

private val README = Regex("""README\.md(?:[#?].*)?$""", RegexOption.IGNORE_CASE)
private val TRANSLATED_README = Regex("""README[-._]([a-z]{2}(?:-[a-z]{2})?)\.md(?:[#?].*)?$""", RegexOption.IGNORE_CASE)
private val DOCUMENT =
    Regex("""^https://(?:raw\.githubusercontent\.com|github\.com)/[^/]+/[^/]+/(?:blob/)?[^/]+/.+\.md(?:[#?].*)?$""", RegexOption.IGNORE_CASE)

/** All that [uri] can be, the best first: a screen takes the first one it can open. */
fun readmeLinks(uri: String): List<ReadmeLink> =
    buildList {
        if (README.containsMatchIn(uri)) add(ReadmeLink.Original)
        TRANSLATED_README.find(uri)?.let { match -> languageOf(match.groupValues[1])?.let { add(ReadmeLink.Translation(it)) } }
        if (DOCUMENT.containsMatchIn(uri)) add(ReadmeLink.Document(uri))
    }

private fun languageOf(code: String): String? {
    val normalized =
        when (code.lowercase()) {
            "cn" -> "zh-CN"
            "tw" -> "zh-TW"
            "jp" -> "ja"
            "kr" -> "ko"
            "br" -> "pt-BR"
            else -> code
        }
    val language =
        SupportedLanguages.all.find { it.code.equals(normalized, ignoreCase = true) }
            ?: SupportedLanguages.all.find { it.code.startsWith(normalized, ignoreCase = true) || normalized.startsWith(it.code, ignoreCase = true) }
    return language?.code
}
