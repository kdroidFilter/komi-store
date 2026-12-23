package zed.rainxch.core.domain.utils

import zed.rainxch.core.domain.model.account.github.GithubAsset
import zed.rainxch.core.domain.model.system.Platform
import zed.rainxch.core.domain.model.system.SystemArchitecture

/** Which files of a release suit a system, and which one to offer first. */
class PlatformAssets(
    private val platform: Platform,
    private val architecture: SystemArchitecture,
    linuxFormats: List<String> = listOf(".appimage", ".deb", ".rpm", ".pkg.tar.zst"),
) {
    private val formats =
        when (platform) {
            Platform.ANDROID -> listOf(".apk")
            Platform.WINDOWS -> listOf(".msi", ".exe")
            Platform.MACOS -> listOf(".dmg", ".pkg")
            Platform.LINUX -> linuxFormats
        }

    fun isInstallable(assetName: String): Boolean {
        val name = assetName.lowercase()
        return formats.any(name::endsWith) && isArchitectureCompatible(name)
    }

    fun choosePrimary(assets: List<GithubAsset>): GithubAsset? {
        if (assets.isEmpty()) return null
        return AssetSelector.choose(
            assets = assets.filter { isArchitectureCompatible(it.name.lowercase()) }.ifEmpty { assets },
            deviceArch = architecture,
            extensionPriority = formats,
        )
    }

    private fun isArchitectureCompatible(name: String): Boolean {
        if (platform == Platform.MACOS) {
            if ("universal" in name || "darwin" in name) return true
            val saysNoArchitecture = listOf("x86_64", "amd64", "arm64", "aarch64").none { it in name }
            if (saysNoArchitecture && (name.endsWith(".dmg") || name.endsWith(".pkg"))) return true
        }
        return AssetArchitectureMatcher.isCompatible(name, architecture)
    }
}
