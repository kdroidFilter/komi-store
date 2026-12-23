package zed.rainxch.core.data.services

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.url.URL
import org.w3c.files.Blob
import org.w3c.files.BlobPropertyBag
import org.w3c.files.FileReader
import org.w3c.files.get
import zed.rainxch.core.domain.helpers.AppLauncher
import zed.rainxch.core.domain.helpers.BrowserHelper
import zed.rainxch.core.domain.helpers.ClipboardHelper
import zed.rainxch.core.domain.helpers.ShareManager
import zed.rainxch.core.domain.model.installation.InstalledApp

object BrowserTabs : BrowserHelper {
    override fun openUrl(
        url: String,
        onFailure: (error: String) -> Unit,
    ) {
        window.open(url, "_blank", "noopener")
    }
}

object BrowserClipboard : ClipboardHelper {
    override fun copy(
        label: String,
        text: String,
    ) {
        window.navigator.clipboard.writeText(text)
    }

    // Reading it needs a permission and a promise: the user pastes
    override fun getText(): String? = null
}

object BrowserShare : ShareManager {
    override fun shareText(text: String) {
        val navigator = window.navigator.asDynamic()
        if (navigator.share != undefined) navigator.share(js("({ text: text })")) else BrowserClipboard.copy("", text)
    }

    override fun shareFile(
        fileName: String,
        content: String,
        mimeType: String,
    ) {
        val address = URL.createObjectURL(Blob(arrayOf(content), BlobPropertyBag(mimeType)))
        (document.createElement("a") as HTMLAnchorElement).apply {
            href = address
            download = fileName
            click()
        }
        window.setTimeout({ URL.revokeObjectURL(address) }, 1_000)
    }

    override fun pickFile(
        mimeType: String,
        onResult: (String?) -> Unit,
    ) {
        val input = document.createElement("input") as HTMLInputElement
        input.type = "file"
        input.accept = mimeType
        input.addEventListener("cancel", { onResult(null) })
        input.onchange = {
            input.files?.get(0)?.let { file ->
                FileReader().apply {
                    onload = { onResult(result as? String) }
                    onerror = { _ -> onResult(null) }
                    readAsText(file)
                }
            }
        }
        input.click()
    }
}

object NoAppLauncher : AppLauncher {
    override suspend fun launchApp(installedApp: InstalledApp): Result<Unit> =
        Result.failure(UnsupportedOperationException("A page cannot launch an app"))

    override suspend fun canLaunchApp(installedApp: InstalledApp) = false
}

class BrowserLocalizationManager : LocalizationManager {
    private var chosen: String? = null

    override fun getCurrentLanguageCode(): String = chosen ?: window.navigator.language

    override fun getPrimaryLanguageCode(): String = getCurrentLanguageCode().substringBefore('-')

    override fun setActiveLanguageTag(tag: String?) {
        chosen = tag?.trim()?.ifEmpty { null }
    }
}

object NoFiles : FileLocationsProvider {
    override fun appDownloadsDir() = ""

    override fun userDownloadsDir() = ""

    override fun setExecutableIfNeeded(path: String) = Unit

    override fun getCacheSizeBytes() = 0L

    override fun clearCacheFiles() = true
}
