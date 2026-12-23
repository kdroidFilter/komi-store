package zed.rainxch.core.data.local.db

import kotlinx.coroutines.flow.Flow
import zed.rainxch.core.data.local.db.dao.FavoriteRepoDao
import zed.rainxch.core.data.local.db.dao.HiddenRepoDao
import zed.rainxch.core.data.local.db.dao.SearchHistoryDao
import zed.rainxch.core.data.local.db.dao.SeenRepoDao
import zed.rainxch.core.data.local.db.dao.StarredRepoDao
import zed.rainxch.core.data.local.db.entities.FavoriteRepoEntity
import zed.rainxch.core.data.local.db.entities.HiddenRepoEntity
import zed.rainxch.core.data.local.db.entities.SearchHistoryEntity
import zed.rainxch.core.data.local.db.entities.SeenRepoEntity
import zed.rainxch.core.data.local.db.entities.StarredRepositoryEntity

private const val RECENT_SEARCHES = 20

class BrowserFavoriteRepoDao : FavoriteRepoDao {
    private val table = BrowserTable("favorite_repos", FavoriteRepoEntity.serializer(), FavoriteRepoEntity::repoId)

    override fun getAllFavorites(): Flow<List<FavoriteRepoEntity>> =
        table.observe { rows -> rows.values.sortedByDescending { it.addedAt } }

    override suspend fun getFavoriteById(repoId: Long): FavoriteRepoEntity? = table[repoId]

    override fun isFavorite(repoId: Long): Flow<Boolean> = table.observe { repoId in it }

    override suspend fun isFavoriteSync(repoId: Long): Boolean = table[repoId] != null

    override suspend fun insertFavorite(repo: FavoriteRepoEntity) = table.put(repo)

    override suspend fun deleteFavorite(repo: FavoriteRepoEntity) = table.remove(repo.repoId)

    override suspend fun deleteFavoriteById(repoId: Long) = table.remove(repoId)

    override suspend fun updateInstallStatus(
        repoId: Long,
        installed: Boolean,
        packageName: String?,
    ) = table.update(repoId) { it.copy(isInstalled = installed, installedPackageName = packageName) }

    override suspend fun updateLatestVersion(
        repoId: Long,
        version: String?,
        releaseUrl: String?,
        timestamp: Long,
    ) = table.update(repoId) { it.copy(latestVersion = version, latestReleaseUrl = releaseUrl, lastSyncedAt = timestamp) }
}

class BrowserStarredRepoDao : StarredRepoDao {
    private val table = BrowserTable("starred_repos", StarredRepositoryEntity.serializer(), StarredRepositoryEntity::repoId)

    override fun getAllStarred(): Flow<List<StarredRepositoryEntity>> =
        table.observe { rows -> rows.values.sortedByDescending { it.starredAt } }

    override suspend fun getStarredById(repoId: Long): StarredRepositoryEntity? = table[repoId]

    override suspend fun isStarred(repoId: Long): Boolean = table[repoId] != null

    override fun isStarredFlow(repoId: Long): Flow<Boolean> = table.observe { repoId in it }

    override suspend fun isStarredSync(repoId: Long): Boolean = isStarred(repoId)

    override suspend fun insertStarred(repo: StarredRepositoryEntity) = table.put(repo)

    override suspend fun insertAllStarred(repos: List<StarredRepositoryEntity>) = table.put(*repos.toTypedArray())

    override suspend fun deleteStarredById(repoId: Long) = table.remove(repoId)

    override suspend fun clearAll() = table.replaceAll(emptyList())

    override suspend fun updateInstallStatus(
        repoId: Long,
        installed: Boolean,
        packageName: String?,
    ) = table.update(repoId) { it.copy(isInstalled = installed, installedPackageName = packageName) }

    override suspend fun updateLatestVersion(
        repoId: Long,
        version: String?,
        releaseUrl: String?,
        timestamp: Long,
    ) = table.update(repoId) { it.copy(latestVersion = version, latestReleaseUrl = releaseUrl, lastSyncedAt = timestamp) }

    override suspend fun getCount(): Int = table.all.size

    override suspend fun getLastSyncTime(): Long? = table.all.maxOfOrNull { it.lastSyncedAt }

    override suspend fun replaceAllStarred(repos: List<StarredRepositoryEntity>) = table.replaceAll(repos)
}

class BrowserSeenRepoDao : SeenRepoDao {
    private val table = BrowserTable("seen_repos", SeenRepoEntity.serializer(), SeenRepoEntity::repoId)

    override fun getAllSeenRepoIds(): Flow<List<Long>> = table.observe { it.keys.toList() }

    override fun getAllSeenRepos(): Flow<List<SeenRepoEntity>> =
        table.observe { rows -> rows.values.sortedByDescending { it.seenAt } }

    override suspend fun insert(entity: SeenRepoEntity) = table.put(entity)

    override suspend fun deleteById(repoId: Long) = table.remove(repoId)

    override suspend fun clearAll() = table.replaceAll(emptyList())
}

class BrowserHiddenRepoDao : HiddenRepoDao {
    private val table = BrowserTable("hidden_repos", HiddenRepoEntity.serializer(), HiddenRepoEntity::repoId)

    override fun getAllHiddenRepoIds(): Flow<List<Long>> = table.observe { it.keys.toList() }

    override fun getAllHiddenRepos(): Flow<List<HiddenRepoEntity>> =
        table.observe { rows -> rows.values.sortedByDescending { it.hiddenAt } }

    override suspend fun insert(entity: HiddenRepoEntity) = table.put(entity)

    override suspend fun deleteById(repoId: Long) = table.remove(repoId)

    override suspend fun clearAll() = table.replaceAll(emptyList())
}

class BrowserSearchHistoryDao : SearchHistoryDao {
    private val table = BrowserTable("search_history", SearchHistoryEntity.serializer(), SearchHistoryEntity::query)

    override fun getRecentSearches(): Flow<List<SearchHistoryEntity>> =
        table.observe { rows -> rows.values.sortedByDescending { it.searchedAt }.take(RECENT_SEARCHES) }

    override suspend fun insert(entity: SearchHistoryEntity) = table.put(entity)

    override suspend fun deleteByQuery(query: String) = table.remove(query)

    override suspend fun clearAll() = table.replaceAll(emptyList())
}
