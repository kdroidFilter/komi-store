package zed.rainxch.details.presentation.markdownviewer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.CancellationToken
import org.intellij.markdown.parser.MarkdownParser
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.texts.getString
import zed.rainxch.details.domain.repository.DetailsRepository
import zed.rainxch.details.domain.repository.TranslationRepository
import zed.rainxch.details.presentation.model.TranslatableText
import zed.rainxch.details.presentation.model.SupportedLanguages
import zed.rainxch.details.presentation.model.TranslationState

private const val RENDER_ENTER_DELAY_MS = 350L

class MarkdownViewerViewModel(
    private val url: String,
    private val detailsRepository: DetailsRepository,
    private val translationRepository: TranslationRepository,
) : ViewModel(),
    TranslatableText {
    private val _state =
        MutableStateFlow(
            MarkdownViewerState(
                url = url,
                filename = url.substringAfterLast("/", "Document").substringBefore("?"),
                deviceLanguageCode = translationRepository.getDeviceLanguageCode(),
            ),
        )
    val state = _state.asStateFlow()

    private var renderJob: Job? = null

    init {
        load()
    }

    fun retry() {
        load()
    }

    override fun translate(targetLanguageCode: String) {
        val markdown = _state.value.markdown
        if (markdown.isBlank()) return
        val displayName = SupportedLanguages.all.firstOrNull { it.code == targetLanguageCode }?.displayName
        _state.update {
            it.copy(
                translation =
                    it.translation.copy(
                        isTranslating = true,
                        targetLanguageCode = targetLanguageCode,
                        targetLanguageDisplayName = displayName,
                        error = null,
                    ),
            )
        }
        viewModelScope.launch {
            runCatching {
                translationRepository.translate(markdown, targetLanguageCode)
            }.onSuccess { result ->
                _state.update {
                    it.copy(
                        translation =
                            it.translation.copy(
                                isTranslating = false,
                                translatedText = result.translatedText,
                                isShowingTranslation = true,
                                detectedSourceLanguage = result.detectedSourceLanguage,
                                error = null,
                            ),
                    )
                }
                recompose()
            }.onFailure { _ ->
                _state.update {
                    it.copy(
                        translation =
                            it.translation.copy(
                                isTranslating = false,
                                error = getString(Texts.translation_failed),
                            ),
                    )
                }
            }
        }
    }

    override fun toggleTranslation() {
        _state.update {
            it.copy(
                translation =
                    it.translation.copy(
                        isShowingTranslation = !it.translation.isShowingTranslation,
                    ),
            )
        }
        recompose()
    }

    override fun clearTranslation() {
        _state.update {
            it.copy(translation = TranslationState())
        }
        recompose()
    }

    override fun showLanguagePicker() {
        _state.update {
            it.copy(
                isLanguagePickerVisible = true,
                languagePickerQuery = "",
                filteredLanguages = SupportedLanguages.all.toImmutableList(),
            )
        }
    }

    override fun dismissLanguagePicker() {
        _state.update { it.copy(isLanguagePickerVisible = false) }
    }

    override fun onLanguageQueryChange(query: String) {
        val filtered =
            if (query.isBlank()) {
                SupportedLanguages.all
            } else {
                SupportedLanguages.all.filter {
                    it.displayName.contains(query, ignoreCase = true) ||
                        it.code.contains(query, ignoreCase = true)
                }
            }
        _state.update { it.copy(languagePickerQuery = query, filteredLanguages = filtered.toImmutableList()) }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                detailsRepository.fetchRawMarkdown(url)
            }.onSuccess { rawMarkdown ->
                if (rawMarkdown != null) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            markdown = rawMarkdown,
                        )
                    }
                    recompose()
                } else {
                    _state.update { it.copy(isLoading = false, errorMessage = getString(Texts.failed_to_load)) }
                }
            }.onFailure { _ ->
                _state.update { it.copy(isLoading = false, errorMessage = getString(Texts.failed_to_load)) }
            }
        }
    }

    private fun recompose() {
        renderJob?.cancel()
        renderJob =
            viewModelScope.launch {
                val translation = _state.value.translation
                val displayed =
                    if (translation.isShowingTranslation && translation.translatedText != null) {
                        translation.translatedText
                    } else {
                        _state.value.markdown
                    }
                val chunks =
                    if (displayed.isEmpty()) {
                        emptyList()
                    } else {
                        withContext(Dispatchers.Default) { chunkMarkdown(displayed) }
                    }
                _state.update {
                    it.copy(markdownChunks = chunks.toImmutableList(), isReadyToRender = false)
                }
                if (displayed.isNotEmpty()) {
                    delay(RENDER_ENTER_DELAY_MS)
                    _state.update { it.copy(isReadyToRender = true) }
                }
            }
    }

    private fun chunkMarkdown(markdown: String): List<String> {
        val flavour = GFMFlavourDescriptor()
        // Typed as CharSequence: the String overload is deprecated.
        val text: CharSequence = markdown
        val parsedTree =
            MarkdownParser(flavour, cancellationToken = CancellationToken.NonCancellable)
                .buildMarkdownTreeFromString(text)
        return parsedTree.children
            .map { node -> markdown.substring(node.startOffset, node.endOffset) }
            .filter { it.isNotBlank() }
    }
}
