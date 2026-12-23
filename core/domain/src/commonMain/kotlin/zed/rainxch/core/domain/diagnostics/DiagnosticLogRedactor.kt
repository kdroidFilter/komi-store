package zed.rainxch.core.domain.diagnostics

object DiagnosticLogRedactor {
    private const val REDACTED = "[REDACTED]"

    private const val SECRET_PARAMETER_NAMES =
        "access_token|refresh_token|id_token|token|api_key|apikey|client_secret|password"

    private val authorizationHeader =
        Regex("""\b(authorization\s*[:=]\s*)(bearer|token|basic)\s+([^\s,;\[\])}"']+)""", RegexOption.IGNORE_CASE)

    private val tokenHeader =
        Regex("""\b(x-github-token|x-access-token|x-auth-token|private-token)\s*[:=]\s*([^\s,;\[\])}"']+)""", RegexOption.IGNORE_CASE)

    private val bearerToken = Regex("""\bbearer\s+([A-Za-z0-9._~+/=-]{8,})""", RegexOption.IGNORE_CASE)

    private val credentialParameter = Regex("""\b($SECRET_PARAMETER_NAMES)=([^&\s'"\[\]()]+)""", RegexOption.IGNORE_CASE)

    // GitHub tokens carry their own prefix, so they're caught even without a header or parameter name.
    private val githubToken = Regex("""\b(?:gh[pousr]_[A-Za-z0-9]{16,}|github_pat_[A-Za-z0-9_]{20,})""")

    fun redact(text: String): String {
        if (text.isEmpty()) return text
        var result = text
        result =
            authorizationHeader.replace(result) { match ->
                "${match.groupValues[1]}${match.groupValues[2]} $REDACTED"
            }
        result =
            tokenHeader.replace(result) { match ->
                "${match.groupValues[1]}: $REDACTED"
            }
        result = bearerToken.replace(result, "Bearer $REDACTED")
        result =
            credentialParameter.replace(result) { match ->
                "${match.groupValues[1]}=$REDACTED"
            }
        result = githubToken.replace(result, REDACTED)
        return result
    }
}
