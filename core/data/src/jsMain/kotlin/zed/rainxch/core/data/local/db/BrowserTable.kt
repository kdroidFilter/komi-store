package zed.rainxch.core.data.local.db

import kotlinx.browser.localStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** A small table of the user's data, in memory and in the browser's storage. */
class BrowserTable<K, V>(
    private val name: String,
    serializer: KSerializer<V>,
    private val key: (V) -> K,
) {
    private val list = ListSerializer(serializer)
    private val rows = MutableStateFlow(read())

    private fun read(): Map<K, V> =
        localStorage
            .getItem(name)
            ?.let { runCatching { json.decodeFromString(list, it) }.getOrNull() }
            .orEmpty()
            .associateBy(key)

    val all: Collection<V> get() = rows.value.values

    operator fun get(id: K): V? = rows.value[id]

    fun <R> observe(query: (Map<K, V>) -> R): Flow<R> = rows.map(query).distinctUntilChanged()

    fun put(vararg added: V) = change { it + added.associateBy(key) }

    fun update(
        id: K,
        transform: (V) -> V,
    ) = change { all -> all[id]?.let { all + (id to transform(it)) } ?: all }

    fun remove(id: K) = change { it - id }

    fun replaceAll(new: Collection<V>) = change { new.associateBy(key) }

    private fun change(transform: (Map<K, V>) -> Map<K, V>) {
        rows.value = transform(rows.value)
        // A full storage loses the change at the next visit, not now
        runCatching { localStorage.setItem(name, json.encodeToString(list, rows.value.values.toList())) }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
