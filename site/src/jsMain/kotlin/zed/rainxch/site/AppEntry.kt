package zed.rainxch.site

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.varabyte.kobweb.compose.KobwebComposeStyles
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.core.App
import com.varabyte.kobweb.silk.SilkFoundationStyles
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.init.layer
import com.varabyte.kobweb.silk.style.layer.SilkLayer
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import kotlinx.browser.document
import kotlinx.browser.window
import zed.rainxch.core.domain.model.appearance.ContentWidth
import org.w3c.dom.HTMLElement
import org.jetbrains.compose.web.css.px
import org.koin.core.context.startKoin
import zed.rainxch.auth.data.di.authModule
import zed.rainxch.core.data.di.coreModule
import zed.rainxch.core.data.di.corePlatformModule
import zed.rainxch.core.data.di.networkModule
import zed.rainxch.core.data.services.readVisitorArchitecture
import zed.rainxch.core.presentation.texts.textSource
import zed.rainxch.details.data.di.detailsModule
import zed.rainxch.devprofile.data.di.devProfileModule
import zed.rainxch.feed.data.di.feedModule
import zed.rainxch.githubstore.MainViewModel
import zed.rainxch.githubstore.app.di.mainModule
import zed.rainxch.githubstore.app.di.whatsNewModule
import zed.rainxch.home.data.di.homeModule
import zed.rainxch.repopages.data.di.repoPagesModule
import zed.rainxch.search.data.di.searchModule

import zed.rainxch.site.navigation.LocalAppStoreOwner
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.SiteTexts
import zed.rainxch.site.theme.LocalLook
import zed.rainxch.site.theme.Look
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.TypeStyle
import zed.rainxch.site.theme.rememberMediaQuery
import zed.rainxch.viewmodels.viewModelsModule

@InitSilk
fun initSiteStyles(ctx: InitSilkContext) {
    ctx.config.initialColorMode =
        if (document.documentElement!!.classList.contains("silk-dark")) ColorMode.DARK else ColorMode.LIGHT

    ctx.stylesheet.layer(SilkLayer.RESET) {
        registerStyleBase("*, ::before, ::after") { Modifier.boxSizing(BoxSizing.BorderBox) }
        registerStyleBase("body, h1, h2, h3, h4, h5, h6, p, ul, ol, figure, pre, dialog") { Modifier.margin(0.px) }
        registerStyleBase("h1, h2, h3, h4, h5, h6, button, input, textarea, select") {
            Modifier.styleModifier { property("font", "inherit") } // no type for `font: inherit`
        }
        registerStyleBase("button:enabled, a, [role=button]") { Modifier.cursor(Cursor.Pointer) }
    }
    ctx.stylesheet.layer(SilkLayer.BASE) {
        registerStyleBase("body") {
            Modifier
                .color(Palette.OnBackground.value())
                .backgroundColor(Palette.Background.value())
                .styleModifier {
                    // Skia, which draws the app's text, smooths it in gray
                    property("-webkit-font-smoothing", "antialiased")
                    property("-webkit-tap-highlight-color", "transparent")
                }
        }
        TextRole.entries.forEach { role ->
            registerStyleBase(".${role.cssClass}") { role.manga.toModifier(role.heading || role == TextRole.Overline) }
            registerStyleBase("[data-personality=classic] .${role.cssClass}") { role.classic.toModifier(role == TextRole.Overline) }
        }
        MangaFonts.forEach { (root, fonts) -> registerStyleBase(root) { fontVariables(fonts.first, fonts.second, "JetBrains Mono") } }
        registerStyleBase(":root[data-personality=classic]") { fontVariables("Nunito", "Nunito", "Geist Mono") }
    }
}

private fun TypeStyle.toModifier(upper: Boolean) =
    Modifier.styleModifier {
        // Not the `font` shorthand: with a variable in it and `font-feature-settings` after it, the export writes it empty
        property("font-family", "var(--font-$family)")
        property("font-size", "${size}px")
        property("line-height", "${drawnLineHeight}px")
        property("font-weight", "$weight")
        property("letter-spacing", "${spacing}em")
        property("font-feature-settings", features)
        property("text-transform", if (upper) "uppercase" else "none")
        // As Compose: no line height above the first line nor under the last one, but never more than the line height.
        // No type for `text-box`
        property("text-box", if (overflowsItsLine) "normal" else "trim-both text")
        property("font-synthesis", if (family == "body") "weight style" else "none")
    }

/** The fonts of each look by language, `KomiScript` in the app: the title's, the text's. The system draws what they lack. */
private val MangaFonts =
    mapOf(
        ":root" to ("Anton" to "Noto Sans"),
        ":root:lang(ru)" to ("Oswald" to "Noto Sans"),
        ":root:lang(ar)" to ("Lalezar" to "Noto Sans"),
        ":root:lang(hi)" to ("Khand" to "Noto Sans"),
        ":root:lang(bn)" to ("Baloo Da 2" to "Noto Sans"),
    )

private fun fontVariables(
    display: String,
    body: String,
    mono: String,
) = Modifier.styleModifier {
    property("--font-display", "\"$display\", \"$body\", sans-serif")
    property("--font-body", "\"$body\", sans-serif")
    property("--font-mono", "\"$mono\", monospace")
}

@App
@Composable
fun AppEntry(content: @Composable () -> Unit) {
    var ready by remember { mutableStateOf(false) }
    remember { startApp() }
    // The texts, and the visitor's processor, which chooses the file to download
    LaunchedEffect(Unit) {
        SiteTexts.load(document.documentElement!!.getAttribute("lang").takeIf { window.localStorage.getItem("look") != null })
        readVisitorArchitecture()
        ready = true
    }

    SilkFoundationStyles()
    KobwebComposeStyles()
    if (!ready) return

    CompositionLocalProvider(LocalAppStoreOwner provides AppStoreOwner) {
        val viewModel = siteViewModel<MainViewModel>(LocalAppStoreOwner.current)
        val state by viewModel.state.collectAsState()
        val systemDark by rememberMediaQuery("(prefers-color-scheme: dark)")
        if (!state.isAppearanceLoaded) return@CompositionLocalProvider

        val look = Look.of(state, systemDark)
        LaunchedEffect(state.appLanguageTag) { SiteTexts.load(state.appLanguageTag) }
        remember(look, SiteTexts.language) { look.show(SiteTexts.language) }
        remember(state.contentWidth) {
            document.documentElement!!.unsafeCast<HTMLElement>().style.setProperty("--content-width-share", "${state.contentWidth.share}vw")
        }
        CompositionLocalProvider(LocalLook provides look) {
            content()
            AppDialogs(state, viewModel::onAction)
        }
    }
}

/** Keeps the view models that last as long as the tab of the browser. */
private object AppStoreOwner : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
}

private fun startApp() {
    textSource = SiteTexts
    startKoin {
        modules(
            mainModule,
            corePlatformModule,
            coreModule,
            networkModule,
            viewModelsModule,
            whatsNewModule,
            authModule,
            detailsModule,
            devProfileModule,
            homeModule,
            feedModule,
            repoPagesModule,
            searchModule,
        )
    }
}

private val ContentWidth.share: Int
    get() =
        when (this) {
            ContentWidth.COMPACT -> 55
            ContentWidth.WIDE -> 75
            ContentWidth.EXTRA_WIDE -> 95
        }
