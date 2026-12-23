package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.repopages.domain.model.SecurityAdvisory
import zed.rainxch.repopages.domain.model.SecurityOverview
import zed.rainxch.repopages.presentation.security.SecurityAction
import zed.rainxch.repopages.presentation.security.SecurityViewModel
import zed.rainxch.repopages.presentation.utils.metaText
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.Markdown
import zed.rainxch.site.components.RepoPageError
import zed.rainxch.site.components.RepoPageLoading
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SeverityBadge
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.tweaks.presentation.feedback.model.summary

/** The advisories and the security policy of a repository: `SecurityRoot` in the app. */
@Page("/repo/{owner}/{name}/security")
@Composable
fun SecurityPage() {
    val params = rememberPageContext().route.params
    val owner = params.getValue("owner")
    val name = params.getValue("name")
    val viewModel = siteViewModel<SecurityViewModel>(LocalPageEntry.current, owner, name)
    val state by viewModel.state.collectAsState()
    val title = stringResource(Texts.repo_pages_security_title)
    val error = state.errorMessage
    val overview = state.overview

    Screen(
        title = "$title · $owner/$name | Komi Store",
        topBar = { KomiTopBar(title, compact = true, backTo = SiteRoutes.repo(owner, name)) },
    ) {
        when {
            state.isLoading -> RepoPageLoading()
            error != null -> RepoPageError(error) { viewModel.onAction(SecurityAction.OnRetry) }
            overview != null -> Overview(overview)
        }
    }
}

@Composable
private fun Overview(overview: SecurityOverview) {
    val muted = Palette.OnSurfaceVariant.value()
    Div(
        Modifier
            .position(Position.Relative)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(10.px)
            .padding(topBottom = 12.px, leftRight = 16.px)
            .toAttrs(),
    ) {
        SectionHeader(Texts.repo_pages_security_advisories_header)
        if (overview.advisories.isEmpty()) KomiText(stringResource(Texts.repo_pages_security_no_advisories), color = muted, tag = "p")
        overview.advisories.forEach { key(it.ghsaId) { AdvisoryCard(it) } }

        SectionHeader(Texts.repo_pages_security_policy_header)
        val policy = overview.securityPolicyMarkdown
        if (policy.isNullOrBlank()) {
            KomiText(stringResource(Texts.repo_pages_security_no_policy), color = muted, tag = "p")
        } else {
            Div(surface().innerPadding(14, 14).toAttrs()) { Markdown(policy) }
        }
    }
}

@Composable
private fun SectionHeader(text: TextKey) {
    KomiText(stringResource(text), Modifier.margin(top = 4.px), TextRole.CardTitle, tag = "h2")
}

@Composable
private fun AdvisoryCard(advisory: SecurityAdvisory) {
    Article(surface().display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(8.px).innerPadding(14, 14).toAttrs()) {
        KomiText(advisory.summary, role = TextRole.ItemTitle, tag = "h3")
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.FlexStart).gap(8.px).toAttrs()) {
            SeverityBadge(advisory.severity)
            val meta = advisory.metaText
            if (meta.isNotEmpty()) KomiText(meta, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value())
        }
        advisory.description?.takeIf { it.isNotBlank() }?.let { Markdown(it) }
    }
}
