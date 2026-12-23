package zed.rainxch.core.data.local.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "search_history")
@Serializable
data class SearchHistoryEntity(
    @PrimaryKey
    val query: String,
    val searchedAt: Long,
)
