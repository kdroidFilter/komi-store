package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.ExternalLink
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.pressable
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.tweaks.presentation.licenses.LicensesViewModel

/** `LicensesRoot` in the app. */
@Page
@Composable
fun LicensesPage() {
    val viewModel = siteViewModel<LicensesViewModel>()
    val state by viewModel.state.collectAsState()
    val title = stringResource(Texts.tweaks_licenses_title)

    Screen(title = "$title | Komi Store", topBar = { KomiTopBar(title, backTo = SiteRoutes.ABOUT) }, screentone = true) {
        Div(Modifier.position(Position.Relative).padding(topBottom = 12.px, leftRight = 16.px).toAttrs()) {
            Div(surface().innerPadding(16, 16).toAttrs()) {
                KomiText(stringResource(Texts.tweaks_licenses_intro_title), tag = "p")
                KomiText(stringResource(Texts.tweaks_licenses_intro_body), Modifier.margin(top = 4.px), color = Palette.OnSurfaceVariant.value(), tag = "p")
            }
            when {
                state.isLoading -> CircularProgress(40.px, Modifier.margin(topBottom = 60.px, leftRight = autoLength))
                state.loadError ->
                    KomiText(
                        stringResource(Texts.tweaks_licenses_load_failed),
                        Modifier.margin(top = 28.px, leftRight = 16.px, bottom = 16.px).role("alert"),
                        color = Palette.Error.value(),
                    )
                else ->
                    Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(8.px).margin(top = 12.px, bottom = 8.px).toAttrs()) {
                        state.libraries?.forEach { library ->
                            ExternalLink(
                                library.url,
                                surface().then(pressable()).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(2.px).innerPadding(12, 16),
                            ) {
                                KomiText(library.name, role = TextRole.CardTitle, maxLines = 1, ellipsis = true)
                                KomiText(library.license, role = TextRole.Mono, color = Palette.OnSurfaceVariant.value())
                            }
                        }
                    }
            }
        }
    }
}
