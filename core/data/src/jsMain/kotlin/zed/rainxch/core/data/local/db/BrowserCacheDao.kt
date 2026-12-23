package zed.rainxch.core.data.local.db

import kotlinx.coroutines.await
import kotlinx.serialization.json.Json
import org.w3c.fetch.Response
import zed.rainxch.core.data.local.db.dao.CacheDao
import zed.rainxch.core.data.local.db.entities.CacheEntryEntity
import kotlin.js.Promise

/** The answers kept between visits, one entry each in the browser's Cache Storage: too large for its local storage. */
class BrowserCacheDao : CacheDao {
    /** What this page already read. */
    private val read = mutableMapOf<String, CacheEntryEntity>()

    override suspend fun getValid(
        key: String,
        now: Long,
    ): CacheEntryEntity? = getAny(key)?.takeIf { it.expiresAt > now }

    override suspend fun getAny(key: String): CacheEntryEntity? =
        read[key] ?: store { match(address(key)).await() }
            ?.let { Json.decodeFromString<CacheEntryEntity>(it.text().await()) }
            ?.also { read[key] = it }

    override suspend fun getValidByPrefix(
        prefix: String,
        now: Long,
    ): List<CacheEntryEntity> = keys().filter { it.startsWith(prefix) }.mapNotNull { getValid(it, now) }

    override suspend fun put(entry: CacheEntryEntity) {
        read[entry.key] = entry
        store { put(address(entry.key), Response(Json.encodeToString(entry))).await() }
    }

    override suspend fun delete(key: String) {
        read -= key
        store { delete(address(key)).await() }
    }

    override suspend fun deleteIfMatches(
        key: String,
        cachedAt: Long,
    ) {
        if (getAny(key)?.cachedAt == cachedAt) delete(key)
    }

    override suspend fun deleteByPrefix(prefix: String) = keys().filter { it.startsWith(prefix) }.forEach { delete(it) }

    override suspend fun deleteExpired(now: Long) = keys().forEach { if (getValid(it, now) == null) delete(it) }

    override suspend fun deleteAll() = keys().forEach { delete(it) }

    private suspend fun keys(): Set<String> =
        read.keys + store { keys().await() }.orEmpty().map { decodeURIComponent(it.url.substringAfterLast('/')) }

    private fun address(key: String) = "/cached/${encodeURIComponent(key)}"

    /** Null where the browser refuses the storage: a private window, a page without https. */
    private suspend fun <T> store(use: suspend CacheStorageEntry.() -> T): T? = runCatching { caches.open("answers").await().use() }.getOrNull()
}

private external interface CacheStorageEntry {
    fun match(url: String): Promise<Response?>

    fun put(
        url: String,
        response: Response,
    ): Promise<Unit>

    fun delete(url: String): Promise<Boolean>

    fun keys(): Promise<Array<CachedRequest>>
}

private external interface CachedRequest {
    val url: String
}

private external interface Caches {
    fun open(name: String): Promise<CacheStorageEntry>
}

private external val caches: Caches

private external fun encodeURIComponent(text: String): String

private external fun decodeURIComponent(text: String): String
