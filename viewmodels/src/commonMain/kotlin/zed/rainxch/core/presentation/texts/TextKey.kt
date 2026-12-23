package zed.rainxch.core.presentation.texts

/** A text of strings.xml by its name: what the view models know of the translations. */
data class TextKey(
    val name: String,
)

/** A text with its arguments, to translate where it is drawn. */
class Text(
    val key: TextKey,
    vararg val arguments: Any,
)

data class PluralKey(
    val name: String,
)

/** Reads the texts in the user's language: Compose's resources in the apps, the page's in the browser. */
interface TextSource {
    suspend fun text(
        key: TextKey,
        vararg arguments: Any,
    ): String

    suspend fun file(path: String): ByteArray
}

/** Set by each app before its first view model. */
lateinit var textSource: TextSource

suspend fun getString(
    key: TextKey,
    vararg arguments: Any,
): String = textSource.text(key, *arguments)
