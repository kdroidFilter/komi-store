package zed.rainxch.core.data.services

import kotlinx.browser.window
import kotlinx.coroutines.await
import zed.rainxch.core.domain.model.apk.ApkPackageInfo
import zed.rainxch.core.domain.model.account.github.GithubAsset
import zed.rainxch.core.domain.model.system.Platform
import zed.rainxch.core.domain.model.system.SystemArchitecture
import zed.rainxch.core.domain.system.InstallOutcome
import zed.rainxch.core.domain.system.Installer
import zed.rainxch.core.domain.system.InstallerInfoExtractor
import zed.rainxch.core.domain.utils.PlatformAssets
import kotlin.js.Promise

private var visitorArchitecture = SystemArchitecture.UNKNOWN

/** Asks the browser for the processor, to call before the first screen: only Chromium says it. */
suspend fun readVisitorArchitecture() {
    val hints = window.navigator.asDynamic().userAgentData ?: return
    val answer = runCatching { hints.getHighEntropyValues(arrayOf("architecture", "bitness")).unsafeCast<Promise<dynamic>>().await() }.getOrNull()
    val is64Bit = answer?.bitness == "64"
    visitorArchitecture =
        when (answer?.architecture) {
            "arm" -> if (is64Bit) SystemArchitecture.AARCH64 else SystemArchitecture.ARM
            "x86" -> if (is64Bit) SystemArchitecture.X86_64 else SystemArchitecture.X86
            else -> SystemArchitecture.UNKNOWN
        }
}

/** Chooses the file for the visitor's system; installing it is up to them, once downloaded. */
class BrowserInstaller(
    platform: Platform,
    private val architecture: SystemArchitecture = visitorArchitecture,
) : Installer {
    private val assets = PlatformAssets(platform, architecture)

    override fun isAssetInstallable(assetName: String) = assets.isInstallable(assetName)

    override fun choosePrimaryAsset(assets: List<GithubAsset>) = this.assets.choosePrimary(assets)

    override fun detectSystemArchitecture() = architecture

    override suspend fun isSupported(extOrMime: String) = false

    override suspend fun ensurePermissionsOrThrow(extOrMime: String) = Unit

    override suspend fun install(
        filePath: String,
        extOrMime: String,
    ) = InstallOutcome.DELEGATED_TO_SYSTEM

    override fun uninstall(packageName: String) = Unit

    override fun isObtainiumInstalled() = false

    override fun openInObtainium(
        repoOwner: String,
        repoName: String,
        onOpenInstaller: () -> Unit,
    ) = Unit

    override fun isAppManagerInstalled() = false

    override fun openInAppManager(
        filePath: String,
        onOpenInstaller: () -> Unit,
    ) = Unit

    override fun getApkInfoExtractor() =
        object : InstallerInfoExtractor {
            override suspend fun extractPackageInfo(filePath: String): ApkPackageInfo? = null
        }

    override fun openApp(packageName: String) = false

    override fun openWithExternalInstaller(filePath: String) = Unit
}
