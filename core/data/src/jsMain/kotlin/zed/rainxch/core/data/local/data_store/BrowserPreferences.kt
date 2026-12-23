package zed.rainxch.core.data.local.data_store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.browser.localStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The same preferences as the apps, in the browser's storage: DataStore's own files don't exist there. */
class BrowserPreferences(
    private val name: String,
) : DataStore<Preferences> {
    private val state = MutableStateFlow(read())
    private val writing = Mutex()

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        writing.withLock {
            transform(state.value).toPreferences().also {
                state.value = it
                localStorage.setItem(name, Json.encodeToString(it.asMap().mapNotNull { (key, value) -> entry(key.name, value) }))
            }
        }

    private fun read(): Preferences {
        val stored = localStorage.getItem(name) ?: return emptyPreferences()
        val entries = runCatching { Json.decodeFromString<List<Entry>>(stored) }.getOrDefault(emptyList())
        return mutablePreferencesOf().apply { entries.forEach { put(it) } }.toPreferences()
    }

    private fun entry(
        name: String,
        value: Any,
    ): Entry? =
        when (value) {
            is Boolean -> Entry(name, Type.Boolean, listOf(value.toString()))
            is String -> Entry(name, Type.String, listOf(value))
            is Long -> Entry(name, Type.Long, listOf(value.toString()))
            is Set<*> -> Entry(name, Type.Strings, value.map { it.toString() })
            // JavaScript has one number type: the key read later says which it is
            is Number -> Entry(name, Type.Double, listOf(value.toString()))
            else -> null
        }

    private fun MutablePreferences.put(entry: Entry) {
        val text = entry.values.firstOrNull().orEmpty()
        when (entry.type) {
            Type.Boolean -> this[booleanPreferencesKey(entry.name)] = text.toBoolean()
            Type.String -> this[stringPreferencesKey(entry.name)] = text
            Type.Long -> this[longPreferencesKey(entry.name)] = text.toLong()
            Type.Strings -> this[stringSetPreferencesKey(entry.name)] = entry.values.toSet()
            Type.Double -> this[doublePreferencesKey(entry.name)] = text.toDouble()
        }
    }

    @Serializable
    private data class Entry(
        val name: String,
        val type: Type,
        val values: List<String>,
    )

    @Serializable
    private enum class Type { Boolean, String, Long, Strings, Double }
}
