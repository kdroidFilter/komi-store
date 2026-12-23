package zed.rainxch.site.pages.details

import androidx.compose.runtime.Composable
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.ShownRepo

/** A repository, beside its list or on its own page. */
@Composable
fun RepoDetails(
    repo: ShownRepo,
    onClose: (() -> Unit)? = null,
) {
    KomiText("${repo.owner}/${repo.name}")
}
