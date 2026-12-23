package zed.rainxch.details.presentation.model

/** What a screen of a long text does with its translation. */
interface TranslatableText {
    fun translate(targetLanguageCode: String)

    fun toggleTranslation()

    fun clearTranslation()

    fun showLanguagePicker()

    fun dismissLanguagePicker()

    fun onLanguageQueryChange(query: String)
}
