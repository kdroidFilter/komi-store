package zed.rainxch.tweaks.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class LanguagePickerOption(
    val id: String,
    val title: String,
    val tag: String?,
)

/** The languages whose name or tag has [query] in it. */
fun List<LanguagePickerOption>.matching(query: String): List<LanguagePickerOption> =
    if (query.isBlank()) this else filter { it.title.contains(query, ignoreCase = true) || it.tag?.contains(query, ignoreCase = true) == true }
