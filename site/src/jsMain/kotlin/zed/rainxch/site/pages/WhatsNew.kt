package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ul
import zed.rainxch.core.domain.model.announcement.WhatsNewEntry
import zed.rainxch.core.domain.model.announcement.WhatsNewSectionType
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.profile.presentation.whatsnew.WhatsNewViewModel
import zed.rainxch.profile.presentation.whatsnew.sectionText
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.UnderBarHeightStyle
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

/** What each version of the app brought: `WhatsNewHistoryScreen`. */
@Page("/whats-new")
@Composable
fun WhatsNewPage() {
    val viewModel = siteViewModel<WhatsNewViewModel>()
    val entries by viewModel.historyEntries.collectAsState()
    val title = stringResource(Texts.whats_new_title)

    Screen(title = "$title | Komi Store", topBar = { KomiTopBar(title, compact = true, backTo = SiteRoutes.PROFILE) }) {
        if (entries.isEmpty()) {
            Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).toAttrs()) {
                KomiText(stringResource(Texts.whats_new_history_empty), color = Palette.OnSurfaceVariant.value(), tag = "p")
            }
            return@Screen
        }
        Div(Modifier.position(Position.Relative).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(16.px).padding(16.px).toAttrs()) {
            entries.forEach { key(it.versionCode) { WhatsNewCard(it) } }
        }
    }
}

@Composable
private fun WhatsNewCard(entry: WhatsNewEntry) {
    Article(surface().display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(12.px).innerPadding(16, 16).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(2.px).toAttrs()) {
            KomiText(entry.versionName, role = TextRole.CardTitle, tag = "h2")
            KomiText(entry.releaseDate, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value())
        }
        entry.sections.forEach { SectionNotes(it.type, it.bullets) }
    }
}

@Composable
private fun SectionNotes(
    type: WhatsNewSectionType,
    bullets: List<String>,
) {
    val color = if (type == WhatsNewSectionType.HEADS_UP) Palette.Error else Palette.Primary
    Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(8.px).toAttrs()) {
        KomiText(stringResource(type.sectionText), role = TextRole.Overline, color = color.value(), tag = "h3")
        Ul(
            surface()
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(8.px)
                .margin(0.px)
                .innerPadding(16, 16)
                .listStyle(ListStyleType.None)
                .toAttrs(),
        ) {
            bullets.forEach { bullet ->
                Li(Modifier.display(DisplayStyle.Flex).gap(10.px).toAttrs()) {
                    KomiText("•", Modifier.ariaHidden(), color = Palette.OnSurfaceVariant.value())
                    KomiText(bullet, Modifier.flex(1, 1, 0.px).minWidth(0.px))
                }
            }
        }
    }
}
