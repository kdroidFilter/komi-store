package zed.rainxch.details.presentation.utils

import zed.rainxch.core.domain.model.account.github.GithubAsset
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.domain.utils.assetPlatformOf
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts

/** The files of a release for one platform. */
data class AssetSection(
    val platform: DiscoveryPlatform,
    val label: TextKey,
    val assets: List<GithubAsset>,
    /** Some of them install on this device. */
    val isForDevice: Boolean,
)

/** [assets] by platform, the one of the device first. */
fun assetSections(
    assets: List<GithubAsset>,
    installableIds: Set<Long>,
): List<AssetSection> {
    val byPlatform = assets.groupBy { assetPlatformOf(it.name) }
    return listOf(
        DiscoveryPlatform.Android to Texts.platform_section_android,
        DiscoveryPlatform.Windows to Texts.platform_section_windows,
        DiscoveryPlatform.Macos to Texts.platform_section_macos,
        DiscoveryPlatform.Linux to Texts.platform_section_linux,
    ).mapNotNull { (platform, label) ->
        val ofPlatform = byPlatform[platform] ?: return@mapNotNull null
        AssetSection(platform, label, ofPlatform, ofPlatform.any { it.id in installableIds })
    }.sortedByDescending { it.isForDevice }
}
