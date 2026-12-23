package zed.rainxch.details.presentation.utils

import zed.rainxch.core.domain.utils.VersionMath
import zed.rainxch.core.presentation.texts.Text
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.details.presentation.DetailsState

/** What the install button says: [enabled] when there is a file to install, [offersUpdate] when it updates the app. */
fun DetailsState.installButtonText(
    enabled: Boolean,
    offersUpdate: Boolean = false,
): Text {
    val installed = installedApp?.takeIf { !it.isPendingInstall }?.installedVersion?.trim()?.takeIf { it.isNotBlank() }
    val selected = selectedRelease?.tagName?.trim()?.takeIf { it.isNotBlank() }
    val latest = allReleases.firstOrNull()?.tagName
    return when {
        !enabled && primaryAsset == null && !selectedHasDeviceBuild -> Text(Texts.no_build_for_this_device)

        !enabled && primaryAsset == null -> Text(Texts.not_available)

        isPendingInstallReady -> Text(Texts.install_ready)

        offersUpdate -> Text(Texts.update_to_version, selected.orEmpty())

        selected != null && listOfNotNull(installed, latest).any { !VersionMath.isExactSameVersion(it, selected) } ->
            Text(Texts.install_version, VersionMath.normalizeVersion(selected).ifBlank { selected })

        else -> Text(Texts.install_latest)
    }
}
