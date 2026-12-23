package zed.rainxch.core.data.services

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import zed.rainxch.core.domain.model.account.github.GithubRelease
import zed.rainxch.core.domain.model.installation.InstalledApp
import zed.rainxch.core.domain.model.installation.ParkedInstallDisposal
import zed.rainxch.core.domain.model.smart_detect.MatchingPreview
import zed.rainxch.core.domain.utils.ResolvedRelease
import zed.rainxch.core.domain.repository.InstalledAppsRepository

/** A browser knows nothing of the apps of the device: none is installed, none is followed. */
object NoInstalledApps : InstalledAppsRepository {
    override fun getAllInstalledApps(): Flow<List<InstalledApp>> = flowOf(emptyList())

    override fun getAppsWithUpdates(): Flow<List<InstalledApp>> = flowOf(emptyList())

    override fun getUpdateCount(): Flow<Int> = flowOf(0)

    override suspend fun getAppByPackage(packageName: String): InstalledApp? = null

    override suspend fun getAppByRepoId(repoId: Long): InstalledApp? = null

    override fun getAppByRepoIdAsFlow(repoId: Long): Flow<InstalledApp?> = flowOf(null)

    override suspend fun getAppsByRepoId(repoId: Long): List<InstalledApp> = emptyList()

    override fun getAppsByRepoIdAsFlow(repoId: Long): Flow<List<InstalledApp>> = flowOf(emptyList())

    override suspend fun isAppInstalled(repoId: Long): Boolean = false

    override suspend fun saveInstalledApp(app: InstalledApp) = Unit

    override suspend fun deleteInstalledApp(packageName: String) = Unit

    override suspend fun checkForUpdates(packageName: String): Boolean = false

    override suspend fun checkForUpdatesWithReleases(
        packageName: String,
        releases: List<GithubRelease>,
    ): Boolean = false

    override suspend fun resolveTrackedRelease(packageName: String): ResolvedRelease? = null

    override suspend fun checkAllForUpdates() = Unit

    override suspend fun updateAppVersion(
        packageName: String,
        newTag: String,
        newReleaseId: Long?,
        newAssetId: Long?,
        newAssetDigest: String?,
        newReleasePublishedAt: String?,
        newAssetName: String?,
        newAssetUrl: String?,
        newVersionName: String,
        newVersionCode: Long,
        signingFingerprint: String?,
        isPendingInstall: Boolean,
    ) = Unit

    override suspend fun clearInstallBinding(packageName: String) = Unit

    override suspend fun updateApp(app: InstalledApp) = Unit

    override suspend fun updateInstalledVersion(
        packageName: String,
        installedVersion: String,
        installedVersionName: String?,
        installedVersionCode: Long,
        isUpdateAvailable: Boolean,
    ) = Unit

    override suspend fun updateSigningFingerprint(
        packageName: String,
        signingFingerprint: String,
    ) = Unit

    override suspend fun updatePendingStatus(
        packageName: String,
        isPending: Boolean,
    ) = Unit

    override suspend fun setIncludePreReleases(
        packageName: String,
        enabled: Boolean,
    ) = Unit

    override suspend fun setUpdateCheckEnabled(
        packageName: String,
        enabled: Boolean,
    ) = Unit

    override suspend fun setAssetFilter(
        packageName: String,
        regex: String?,
        fallbackToOlderReleases: Boolean,
    ) = Unit

    override suspend fun setPreferredVariant(
        packageName: String,
        variant: String?,
        tokens: String?,
        glob: String?,
        pickedIndex: Int?,
        siblingCount: Int?,
    ) = Unit

    override suspend fun clearPreferredVariant(packageName: String) = Unit

    override suspend fun setSkippedReleaseTag(
        packageName: String,
        tag: String?,
    ) = Unit

    override fun getAppsWithSkippedReleaseTag(): Flow<List<InstalledApp>> = flowOf(emptyList())

    override suspend fun setPendingInstallFilePath(
        packageName: String,
        path: String?,
        version: String?,
        assetName: String?,
    ) = Unit

    override suspend fun markAwaitingInstall(
        packageName: String,
        path: String,
        version: String?,
        assetName: String?,
        releaseId: Long?,
        assetId: Long?,
        releasePublishedAt: String?,
        assetDigest: String?,
    ) = Unit

    override suspend fun discardParkedInstall(
        packageName: String,
        expectedPath: String?,
    ): ParkedInstallDisposal = ParkedInstallDisposal.Discarded

    override suspend fun previewMatchingAssets(
        owner: String,
        repo: String,
        regex: String?,
        includePreReleases: Boolean,
        fallbackToOlderReleases: Boolean,
    ): MatchingPreview = MatchingPreview(release = null, matchedAssets = emptyList())

    override suspend fun <R> executeInTransaction(block: suspend () -> R): R = block()
}
