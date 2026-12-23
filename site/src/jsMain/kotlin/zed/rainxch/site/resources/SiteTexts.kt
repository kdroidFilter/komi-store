package zed.rainxch.site.resources

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.navigation.BasePath
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.khronos.webgl.Int8Array
import zed.rainxch.core.presentation.texts.PluralKey
import zed.rainxch.core.presentation.texts.Text
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.TextSource

private external object Intl {
    class PluralRules(
        language: String,
    ) {
        fun select(count: Int): String
    }
}

/** The app's translations, one JSON file per language, loaded before the first screen. */
object SiteTexts : TextSource {
    private val languages = listOf("en", "ar", "bn", "es", "fr", "hi", "it", "ja", "ko", "pl", "ru", "tr", "zh-CN", "zh-TW")
    private val argument = Regex("""%(?:(\d+)\$)?(\d*)([sd%])""")

    private var texts by mutableStateOf<dynamic>(null)
    private var rules = Intl.PluralRules("en")

    /** The language on the screen. */
    var language by mutableStateOf<String?>(null)
        private set

    /** Shows the language of [tag], or the browser's when it is null. */
    suspend fun load(tag: String?) {
        val chosen = (listOfNotNull(tag) + window.navigator.languages).firstNotNullOfOrNull(::languageOf) ?: "en"
        if (chosen == language) return
        texts = window.fetch(BasePath.prependTo("/texts/$chosen.json")).await().json().await()
        rules = Intl.PluralRules(chosen)
        language = chosen
    }

    private fun languageOf(tag: String): String? {
        val parts = tag.replace('_', '-').split('-')
        if (parts[0] == "zh") return if (parts.drop(1).any { it in listOf("TW", "HK", "MO", "Hant") }) "zh-TW" else "zh-CN"
        return parts[0].takeIf { it in languages }
    }

    fun get(
        key: TextKey,
        vararg arguments: Any,
    ): String = fill(raw(key.name) as? String ?: key.name, arguments)

    fun plural(
        key: PluralKey,
        count: Int,
        vararg arguments: Any,
    ): String {
        val forms = raw(key.name) ?: return key.name
        return fill((forms[rules.select(count)] ?: forms["other"]) as String, arguments)
    }

    private fun raw(name: String): dynamic {
        val all = texts ?: return null
        return all[name]
    }

    override suspend fun text(
        key: TextKey,
        vararg arguments: Any,
    ): String = get(key, *arguments)

    override suspend fun file(path: String): ByteArray {
        val response = window.fetch(BasePath.prependTo("/files/$path")).await()
        check(response.ok) { "$path: ${response.status}" }
        return Int8Array(response.arrayBuffer().await()).unsafeCast<ByteArray>()
    }

    /** The format strings of Android: %s, %2$d, %02d, %%. */
    private fun fill(
        text: String,
        arguments: Array<out Any>,
    ): String {
        if ('%' !in text || arguments.isEmpty()) return text
        var next = 0
        return argument.replace(text) { match ->
            val (index, width, kind) = match.destructured
            if (kind == "%") return@replace "%"
            val value = arguments.getOrNull(index.toIntOrNull()?.minus(1) ?: next++)?.toString().orEmpty()
            if (width.startsWith("0")) value.padStart(width.toInt(), '0') else value
        }
    }
}

fun stringResource(
    key: TextKey,
    vararg arguments: Any,
): String = SiteTexts.get(key, *arguments)

fun stringResource(text: Text): String = SiteTexts.get(text.key, *text.arguments)

fun pluralStringResource(
    key: PluralKey,
    count: Int,
    vararg arguments: Any,
): String = SiteTexts.plural(key, count, *arguments)
