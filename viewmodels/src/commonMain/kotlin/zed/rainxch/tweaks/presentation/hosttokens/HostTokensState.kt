package zed.rainxch.tweaks.presentation.hosttokens

import zed.rainxch.core.domain.model.account.ForgeKind
import zed.rainxch.core.domain.model.account.HostToken
import zed.rainxch.core.presentation.texts.TextKey

data class HostTokensState(
    val tokens: List<HostToken> = emptyList(),
    val validationByHost: Map<String, ValidationLine> = emptyMap(),
    val validatingHosts: Set<String> = emptySet(),
    val draftMode: DraftMode = DraftMode.Closed,
    val draftForge: ForgeKind? = null,
    val draftHost: String = "",
    val draftHostNormalized: String = "",
    val draftToken: String = "",
    val draftDisplayName: String = "",
    val draftHostError: TextKey? = null,
    val draftTokenError: TextKey? = null,
    val draftDetectedTokenKind: String? = null,
    val isLoading: Boolean = false,
    val isOAuthSignedInToGithub: Boolean = false,
    val pendingUndoDelete: HostToken? = null,
) {
    /** The forges to propose. GitHub is left out while the app is signed in to it, unless it has a token. */
    val visiblePresetForges: List<ForgeKind>
        get() {
            val storedHosts = tokens.map { it.host }.toSet()
            return ForgeKind.entries.filter { kind ->
                kind.tokenHost in storedHosts || kind != ForgeKind.GITHUB || !isOAuthSignedInToGithub
            }
        }
}
