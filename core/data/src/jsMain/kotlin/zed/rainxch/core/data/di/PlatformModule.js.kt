package zed.rainxch.core.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import zed.rainxch.core.data.local.data_store.BrowserPreferences
import zed.rainxch.core.data.local.db.BrowserCacheDao
import zed.rainxch.core.data.local.db.BrowserFavoriteRepoDao
import zed.rainxch.core.data.local.db.BrowserHiddenRepoDao
import zed.rainxch.core.data.local.db.BrowserSearchHistoryDao
import zed.rainxch.core.data.local.db.BrowserSeenRepoDao
import zed.rainxch.core.data.local.db.BrowserStarredRepoDao
import zed.rainxch.core.data.local.db.dao.CacheDao
import zed.rainxch.core.data.local.db.dao.FavoriteRepoDao
import zed.rainxch.core.data.local.db.dao.HiddenRepoDao
import zed.rainxch.core.data.local.db.dao.SearchHistoryDao
import zed.rainxch.core.data.local.db.dao.SeenRepoDao
import zed.rainxch.core.data.local.db.dao.StarredRepoDao
import zed.rainxch.core.data.services.BrowserClipboard
import zed.rainxch.core.data.services.BrowserInstaller
import zed.rainxch.core.data.services.BrowserLocalizationManager
import zed.rainxch.core.data.services.BrowserShare
import zed.rainxch.core.data.services.BrowserTabs
import zed.rainxch.core.data.services.FileLocationsProvider
import zed.rainxch.core.data.services.LocalizationManager
import zed.rainxch.core.data.services.NoApkInspector
import zed.rainxch.core.data.services.NoAppLauncher
import zed.rainxch.core.data.services.NoBackgroundUpdates
import zed.rainxch.core.data.services.NoDigestVerifier
import zed.rainxch.core.data.services.NoDownloader
import zed.rainxch.core.data.services.NoDownloads
import zed.rainxch.core.data.services.NoFiles
import zed.rainxch.core.data.services.NoImport
import zed.rainxch.core.data.services.NoInstallNotifications
import zed.rainxch.core.data.services.NoInstalledApps
import zed.rainxch.core.data.services.NoInstallers
import zed.rainxch.core.data.services.NoOemRestrictions
import zed.rainxch.core.data.services.NoPackages
import zed.rainxch.core.data.services.NoPrivilegedInstaller
import zed.rainxch.core.data.services.NoProxyTest
import zed.rainxch.core.domain.diagnostics.DiagnosticSessionController
import zed.rainxch.core.domain.diagnostics.NoOpDiagnosticSessionController
import zed.rainxch.core.domain.helpers.AppLauncher
import zed.rainxch.core.domain.helpers.BrowserHelper
import zed.rainxch.core.domain.helpers.ClipboardHelper
import zed.rainxch.core.domain.helpers.ShareManager
import zed.rainxch.core.domain.network.DigestVerifier
import zed.rainxch.core.domain.network.Downloader
import zed.rainxch.core.domain.network.ProxyTester
import zed.rainxch.core.domain.repository.ExternalImportRepository
import zed.rainxch.core.domain.repository.ExternalInstallerRepository
import zed.rainxch.core.domain.repository.InstalledAppsRepository
import zed.rainxch.core.domain.system.AggressiveOemDetector
import zed.rainxch.core.domain.system.ApkInspector
import zed.rainxch.core.domain.system.DownloadOrchestrator
import zed.rainxch.core.domain.system.DownloadProgressNotifier
import zed.rainxch.core.domain.system.Installer
import zed.rainxch.core.domain.system.InstallerStatusProvider
import zed.rainxch.core.domain.system.PackageMonitor
import zed.rainxch.core.domain.system.PendingInstallNotifier
import zed.rainxch.core.domain.system.UpdateScheduleManager

actual val corePlatformModule: Module =
    module {
        // The user's data, in the browser
        single<FavoriteRepoDao> { BrowserFavoriteRepoDao() }
        single<StarredRepoDao> { BrowserStarredRepoDao() }
        single<SeenRepoDao> { BrowserSeenRepoDao() }
        single<HiddenRepoDao> { BrowserHiddenRepoDao() }
        single<SearchHistoryDao> { BrowserSearchHistoryDao() }
        single<CacheDao> { BrowserCacheDao() }
        single<DataStore<Preferences>> { BrowserPreferences("preferences") }
        single<DataStore<Preferences>>(named("announcements")) { BrowserPreferences("announcements") }
        single<KSafe>(named("tokens")) { KSafe(fileName = "ghs_tokens") }
        single<KSafe>(named("prefs")) { KSafe(fileName = "ghs_prefs") }
        single<KSafe>(named("announcements_cache")) { KSafe(fileName = "ghs_announcements") }

        // What a page does its own way
        single<BrowserHelper> { BrowserTabs }
        single<ClipboardHelper> { BrowserClipboard }
        single<ShareManager> { BrowserShare }
        single<LocalizationManager> { BrowserLocalizationManager() }
        single<Installer> { BrowserInstaller(platform = get()) }

        // What it cannot do
        single<InstalledAppsRepository> { NoInstalledApps }
        single<ExternalImportRepository> { NoImport }
        single<ExternalInstallerRepository> { NoInstallers }
        single<Downloader> { NoDownloader }
        single<DownloadOrchestrator> { NoDownloads }
        single<DigestVerifier> { NoDigestVerifier }
        single<ProxyTester> { NoProxyTest }
        single<PackageMonitor> { NoPackages }
        single<ApkInspector> { NoApkInspector }
        single<InstallerStatusProvider> { NoPrivilegedInstaller }
        single<AggressiveOemDetector> { NoOemRestrictions }
        single<UpdateScheduleManager> { NoBackgroundUpdates }
        single<PendingInstallNotifier> { NoInstallNotifications }
        single<DownloadProgressNotifier> { NoInstallNotifications }
        single<AppLauncher> { NoAppLauncher }
        single<FileLocationsProvider> { NoFiles }
        single<DiagnosticSessionController> { NoOpDiagnosticSessionController }
    }
