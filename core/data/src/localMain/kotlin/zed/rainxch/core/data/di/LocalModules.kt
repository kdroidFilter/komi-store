package zed.rainxch.core.data.di

import org.koin.dsl.module
import org.koin.core.qualifier.named
import zed.rainxch.core.data.repository.ExternalImportRepositoryImpl
import zed.rainxch.core.domain.repository.ExternalImportRepository
import zed.rainxch.core.domain.system.ExternalAppScanner
import zed.rainxch.core.data.local.db.AppDatabase
import zed.rainxch.core.data.local.db.dao.CacheDao
import zed.rainxch.core.data.local.db.dao.ExternalLinkDao
import zed.rainxch.core.data.local.db.dao.FavoriteRepoDao
import zed.rainxch.core.data.local.db.dao.HiddenRepoDao
import zed.rainxch.core.data.local.db.dao.InstalledAppDao
import zed.rainxch.core.data.local.db.dao.SearchHistoryDao
import zed.rainxch.core.data.local.db.dao.SeenRepoDao
import zed.rainxch.core.data.local.db.dao.SigningFingerprintDao
import zed.rainxch.core.data.local.db.dao.StarredRepoDao
import zed.rainxch.core.data.local.db.dao.UpdateHistoryDao
import zed.rainxch.core.data.network.ProxyTesterImpl
import zed.rainxch.core.data.repository.InstalledAppsRepositoryImpl
import zed.rainxch.core.data.services.DefaultDownloadOrchestrator
import zed.rainxch.core.domain.network.ProxyTester
import zed.rainxch.core.domain.repository.InstalledAppsRepository
import zed.rainxch.core.domain.system.DownloadOrchestrator

/** What only the installed apps have: the packages of the device and the files to install. */
val installedAppsModule =
    module {
        single<InstalledAppsRepository> {
            InstalledAppsRepositoryImpl(
                database = get(),
                installedAppsDao = get(),
                historyDao = get(),
                installer = get(),
                clientProvider = get(),
                backendApiClient = get(),
                forgejoClientRegistry = get(),
                packageMonitor = get(),
                digestVerifier = get(),
            )
        }

        single<ExternalImportRepository> {
            ExternalImportRepositoryImpl(
                scanner = get<ExternalAppScanner>(),
                externalLinkDao = get(),
                installedAppDao = get(),
                signingFingerprintDao = get(),
                ksafe = get(qualifier = named("prefs")),
                legacyDataStore = get(),
                externalMatchApi = get(),
                backendClient = get(),
                forgejoClientRegistry = get(),
                tweaksRepository = get(),
                starredRepository = get(),
            )
        }

        single<ProxyTester> {
            ProxyTesterImpl()
        }

        single<DownloadOrchestrator> {
            DefaultDownloadOrchestrator(
                downloader = get(),
                multiSourceDownloader = get(),
                assetSourceRefetcher = get(),
                digestVerifier = get(),
                installer = get(),
                installedAppsRepository = get(),
                pendingInstallNotifier = get(),
                appScope = get(),
                systemInstallSerializer = get(),
                tokenStore = get(),
            )
        }
    }

val databaseModule =
    module {
        single<FavoriteRepoDao> {
            get<AppDatabase>().favoriteRepoDao
        }

        single<InstalledAppDao> {
            get<AppDatabase>().installedAppDao
        }

        single<StarredRepoDao> {
            get<AppDatabase>().starredReposDao
        }

        single<UpdateHistoryDao> {
            get<AppDatabase>().updateHistoryDao
        }

        single<CacheDao> {
            get<AppDatabase>().cacheDao
        }

        single<SeenRepoDao> {
            get<AppDatabase>().seenRepoDao
        }

        single<HiddenRepoDao> {
            get<AppDatabase>().hiddenRepoDao
        }

        single<SearchHistoryDao> {
            get<AppDatabase>().searchHistoryDao
        }

        single<ExternalLinkDao> {
            get<AppDatabase>().externalLinkDao
        }

        single<SigningFingerprintDao> {
            get<AppDatabase>().signingFingerprintDao
        }
    }
