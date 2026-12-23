package zed.rainxch.core.data.services

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import zed.rainxch.core.domain.model.apk.ApkInspection
import zed.rainxch.core.domain.model.installation.DhizukuAvailability
import zed.rainxch.core.domain.model.installation.DownloadProgress
import zed.rainxch.core.domain.model.installation.ExternalInstallerApp
import zed.rainxch.core.domain.model.installation.RootAvailability
import zed.rainxch.core.domain.model.installation.ShizukuAvailability
import zed.rainxch.core.domain.network.AssetIdentity
import zed.rainxch.core.domain.network.DigestVerifier
import zed.rainxch.core.domain.network.Downloader
import zed.rainxch.core.domain.network.ProxyTestOutcome
import zed.rainxch.core.domain.network.ProxyTester
import zed.rainxch.core.domain.repository.ExternalImportRepository
import zed.rainxch.core.domain.repository.ExternalInstallerRepository
import zed.rainxch.core.domain.system.AggressiveOemDetector
import zed.rainxch.core.domain.system.ApkInspector
import zed.rainxch.core.domain.system.DownloadOrchestrator
import zed.rainxch.core.domain.system.DownloadProgressNotifier
import zed.rainxch.core.domain.system.DownloadSpec
import zed.rainxch.core.domain.system.ExternalAppCandidate
import zed.rainxch.core.domain.system.ExternalDecisionSnapshot
import zed.rainxch.core.domain.system.InstallOutcome
import zed.rainxch.core.domain.system.InstallerStatusProvider
import zed.rainxch.core.domain.system.OrchestratedDownload
import zed.rainxch.core.domain.system.PackageMonitor
import zed.rainxch.core.domain.system.PendingInstallNotifier
import zed.rainxch.core.domain.system.RepoMatchResult
import zed.rainxch.core.domain.system.RepoMatchSuggestion
import zed.rainxch.core.domain.system.ScanResult
import zed.rainxch.core.domain.system.UpdateScheduleManager

// What the common view models ask of the device and a page cannot do: installing, reading the
// installed packages, notifying in the background, going through a proxy.

object NoPackages : PackageMonitor {
    override suspend fun isPackageInstalled(packageName: String) = false

    override suspend fun getInstalledPackageInfo(packageName: String) = null

    override suspend fun getAllInstalledPackageNames() = emptySet<String>()

    override suspend fun getAllInstalledApps() = emptyList<zed.rainxch.core.domain.model.installation.DeviceApp>()

    override fun canEnumerateInstalledPackages() = false
}

object NoApkInspector : ApkInspector {
    override suspend fun inspectFile(filePath: String): ApkInspection? = null

    override suspend fun inspectInstalled(packageName: String): ApkInspection? = null
}

object NoInstallers : ExternalInstallerRepository {
    override suspend fun listInstallers(): List<ExternalInstallerApp> = emptyList()
}

object NoPrivilegedInstaller : InstallerStatusProvider {
    override val shizukuAvailability: StateFlow<ShizukuAvailability> = MutableStateFlow(ShizukuAvailability.UNAVAILABLE)
    override val dhizukuAvailability: StateFlow<DhizukuAvailability> = MutableStateFlow(DhizukuAvailability.UNAVAILABLE)
    override val rootAvailability: StateFlow<RootAvailability> = MutableStateFlow(RootAvailability.UNAVAILABLE)

    override fun requestShizukuPermission() = Unit

    override fun requestDhizukuPermission() = Unit

    override fun requestRootPermission() = Unit
}

object NoOemRestrictions : AggressiveOemDetector {
    override fun isAggressiveOem() = false

    override fun isBatteryOptimizationIgnored() = true

    override fun openBatteryOptimizationSettings() = false
}

object NoBackgroundUpdates : UpdateScheduleManager {
    override fun reschedule(intervalHours: Long) = Unit

    override fun cancel() = Unit
}

object NoInstallNotifications : PendingInstallNotifier, DownloadProgressNotifier {
    override fun notifyPending(
        packageName: String,
        repoOwner: String,
        repoName: String,
        appName: String,
        versionTag: String,
    ) = Unit

    override fun clearPending(packageName: String) = Unit

    override fun notifyProgress(
        packageName: String,
        appName: String,
        versionTag: String,
        percent: Int?,
        bytesDownloaded: Long,
        totalBytes: Long?,
        paused: Boolean,
    ) = Unit

    override fun clearProgress(packageName: String) = Unit
}

object NoProxyTest : ProxyTester {
    override suspend fun test(config: zed.rainxch.core.domain.model.settings.ProxyConfig): ProxyTestOutcome =
        ProxyTestOutcome.Failure.ProxyUnreachable
}

/** The browser checks nothing of a file it downloads itself. */
object NoDigestVerifier : DigestVerifier {
    override suspend fun verify(
        filePath: String,
        expectedDigest: String,
    ): String? = null

    override suspend fun computeSha256(filePath: String): String? = null
}

/** The site downloads through real links: no download goes through the app. */
object NoDownloader : Downloader {
    override fun download(
        url: String,
        suggestedFileName: String?,
        bypassMirror: Boolean,
        identity: AssetIdentity?,
    ): Flow<DownloadProgress> = emptyFlow()

    override suspend fun saveToFile(
        url: String,
        suggestedFileName: String?,
    ): String = url

    override suspend fun getDownloadedFilePath(fileName: String): String? = null

    override suspend fun cancelDownload(fileName: String) = false

    override suspend fun discardPartial(fileName: String) = false

    override suspend fun reclaimOrphanedPartials(claimedNames: Set<String>) = 0
}

object NoDownloads : DownloadOrchestrator {
    override val downloads: StateFlow<Map<String, OrchestratedDownload>> = MutableStateFlow(emptyMap())

    override fun observe(packageName: String): Flow<OrchestratedDownload?> = flowOf(null)

    override suspend fun enqueue(spec: DownloadSpec): String = spec.packageName

    override suspend fun downgradeToDeferred(packageName: String) = Unit

    override suspend fun cancel(packageName: String) = Unit

    override suspend fun resume(packageName: String) = Unit

    override suspend fun retry(packageName: String) = Unit

    override suspend fun discard(packageName: String) = Unit

    override suspend fun installPending(packageName: String): InstallOutcome? = null

    override fun dismiss(packageName: String) = Unit
}

object NoImport : ExternalImportRepository {
    private val nothing =
        ScanResult(
            totalCandidates = 0,
            newCandidates = 0,
            autoLinked = 0,
            pendingReview = 0,
            durationMillis = 0,
            permissionGranted = false,
        )

    override fun pendingCandidatesFlow(): Flow<List<ExternalAppCandidate>> = flowOf(emptyList())

    override fun pendingCandidateCountFlow(): Flow<Int> = flowOf(0)

    override suspend fun scheduleInitialScanIfNeeded() = Unit

    override suspend fun runFullScan(includeUnverified: Boolean): ScanResult = nothing

    override suspend fun runDeltaScan(changedPackageNames: Set<String>): ScanResult = nothing

    override suspend fun resolveMatches(candidates: List<ExternalAppCandidate>): List<RepoMatchResult> = emptyList()

    override suspend fun linkManually(
        packageName: String,
        owner: String,
        repo: String,
        source: String,
    ): Result<Unit> = Result.failure(UnsupportedOperationException("No installed app in a browser"))

    override suspend fun skipPackage(
        packageName: String,
        neverAsk: Boolean,
    ) = Unit

    override suspend fun unlink(packageName: String) = Unit

    override suspend fun snapshotDecision(packageName: String): ExternalDecisionSnapshot? = null

    override suspend fun restoreDecision(snapshot: ExternalDecisionSnapshot) = Unit

    override suspend fun rescanSinglePackage(packageName: String): RepoMatchResult? = null

    override suspend fun searchRepos(query: String): Result<List<RepoMatchSuggestion>> = Result.success(emptyList())

    override suspend fun syncSigningFingerprintSeed() = Unit

    override suspend fun pruneExpiredSkips() = Unit

    override suspend fun isPermissionGranted() = false
}
