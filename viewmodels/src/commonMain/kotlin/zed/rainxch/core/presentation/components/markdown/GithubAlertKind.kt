package zed.rainxch.core.presentation.components.markdown

enum class GithubAlertKind(
    val token: String,
) {
    NOTE("NOTE"),
    TIP("TIP"),
    IMPORTANT("IMPORTANT"),
    WARNING("WARNING"),
    CAUTION("CAUTION"),
    ;

    companion object {
        private val PATTERN = Regex("""^\s*\[!(NOTE|TIP|IMPORTANT|WARNING|CAUTION)\]\s*$""")

        fun parse(blockquoteText: String): Match? {
            val stripped =
                blockquoteText
                    .lineSequence()
                    .map { line -> line.trimStart().removePrefix(">").trimStart() }
                    .toList()
            if (stripped.isEmpty()) return null
            val first = stripped.first()
            val match = PATTERN.matchEntire(first) ?: return null
            val kind = entries.firstOrNull { it.token == match.groupValues[1] } ?: return null
            val body = stripped.drop(1).joinToString("\n").trim()
            return Match(kind, body)
        }
    }

    data class Match(
        val kind: GithubAlertKind,
        val body: String,
    )
}
