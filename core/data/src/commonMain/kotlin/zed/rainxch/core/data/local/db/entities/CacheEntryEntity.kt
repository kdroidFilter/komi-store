package zed.rainxch.core.data.local.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "cache_entries")
@Serializable
data class CacheEntryEntity(
    @PrimaryKey
    val key: String,
    val jsonData: String,
    val cachedAt: Long,
    val expiresAt: Long,
)
