package zed.rainxch.core.presentation.components.markdown

private const val DETAILS_INFO_PREFIX = "ghs-details"

fun infoStringForDetails(infoString: String): String? {
    val trimmed = infoString.trim()
    return when {
        trimmed == DETAILS_INFO_PREFIX -> ""
        trimmed.startsWith("$DETAILS_INFO_PREFIX|") -> trimmed.removePrefix("$DETAILS_INFO_PREFIX|")
        else -> null
    }
}

fun decodeDetailsSummary(encoded: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < encoded.length) {
        val c = encoded[i]
        if (c == '%' && i + 2 < encoded.length) {
            val hex = encoded.substring(i + 1, i + 3)
            val code = hex.toIntOrNull(16)
            if (code != null) {
                out.append(code.toChar())
                i += 3
                continue
            }
        }
        out.append(c)
        i++
    }
    return out.toString()
}
