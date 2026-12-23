package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Code
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.TagElement
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.core.presentation.utils.relativeLong
import zed.rainxch.devprofile.domain.model.DeveloperProfile
import zed.rainxch.devprofile.domain.model.DeveloperRepository
import zed.rainxch.devprofile.domain.model.RepoFilterType
import zed.rainxch.devprofile.domain.model.RepoSortType
import zed.rainxch.devprofile.presentation.DeveloperProfileAction
import zed.rainxch.devprofile.presentation.DeveloperProfileState
import zed.rainxch.devprofile.presentation.DeveloperProfileViewModel
import zed.rainxch.devprofile.presentation.IdentityLink
import zed.rainxch.devprofile.presentation.bioParts
import zed.rainxch.devprofile.presentation.blogLink
import zed.rainxch.devprofile.presentation.companyLink
import zed.rainxch.devprofile.presentation.emptyText
import zed.rainxch.devprofile.presentation.labelText
import zed.rainxch.devprofile.presentation.twitterLink
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.ContributionCard
import zed.rainxch.site.components.CoverLinkStyle
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.Dropdown
import zed.rainxch.site.components.ErrorBar
import zed.rainxch.site.components.ExternalLink
import zed.rainxch.site.components.FavoriteToggle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiChip
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.MenuItem
import zed.rainxch.site.components.OverCoverLink
import zed.rainxch.site.components.Picture
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SiteLink
import zed.rainxch.site.components.TonalBadge
import zed.rainxch.site.components.TonalBadgeStyle
import zed.rainxch.site.components.UnderBarHeightStyle
import zed.rainxch.site.components.ariaPressed
import zed.rainxch.site.components.icon
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.lines
import zed.rainxch.site.components.pressable
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.LocalPageEntry
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.formatCount
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.site.theme.on

/** `DeveloperProfileRoot` in the app. */
@Page("/developer/{login}")
@Composable
fun DeveloperPage() {
    val login = rememberPageContext().route.params.getValue("login")
    val viewModel = siteViewModel<DeveloperProfileViewModel>(LocalPageEntry.current, login)
    val state by viewModel.state.collectAsState()
    val profile = state.profile
    val error = state.errorMessage

    Screen(
        title = "${profile?.name ?: login} | Komi Store",
        topBar = {
            KomiTopBar(
                login,
                compact = true,
                backTo = SiteRoutes.EXPLORE,
                actions = profile?.let { { KomiIconButton(Icons.Rounded.OpenInBrowser, stringResource(Texts.open_repository), href = it.htmlUrl) } },
            )
        },
    ) {
        when {
            state.isLoading -> Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).toAttrs()) { CircularProgress(40.px) }
            profile != null -> Profile(profile, state, viewModel::onAction)
            error != null -> LoadError(error) { viewModel.onAction(DeveloperProfileAction.OnRetry) }
        }
        if (error != null && profile != null) {
            ErrorBar(error, { viewModel.onAction(DeveloperProfileAction.OnRetry) }) { viewModel.onAction(DeveloperProfileAction.OnDismissError) }
        }
    }
}

@Composable
private fun LoadError(
    message: String,
    onRetry: () -> Unit,
) {
    Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).padding(32.px).toAttrs()) {
        KomiIcon(Icons.Filled.Error, Modifier.color(Palette.Error.value()), 64.px)
        KomiText(stringResource(Texts.error_generic, message), Modifier.margin(topBottom = 16.px), TextRole.CardTitle, maxLines = 3, tag = "h2")
        KomiButton(onRetry, stringResource(Texts.retry))
    }
}

@Composable
private fun Profile(
    profile: DeveloperProfile,
    state: DeveloperProfileState,
    onAction: (DeveloperProfileAction) -> Unit,
) {
    Div(
        Modifier
            .position(Position.Relative)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(12.px)
            .padding(topBottom = 8.px, leftRight = 12.px)
            .toAttrs(),
    ) {
        ProfileCard(profile)
        if (!profile.isOrganization) ContributionCard(state.contributions, state.isLoadingContributions)
        IdentityCard(profile)
        RepoControls(state, onAction)
        when {
            state.isLoadingRepos -> Div(CenteredStyle.toModifier().padding(32.px).toAttrs()) { CircularProgress(40.px) }

            state.filteredRepositories.isEmpty() ->
                Div(CenteredStyle.toModifier().padding(32.px).gap(12.px).color(Palette.OnSurfaceVariant.value()).toAttrs()) {
                    KomiIcon(Icons.Filled.FolderOff, size = 48.px)
                    KomiText(stringResource(state.currentFilter.emptyText), maxLines = 2, tag = "p")
                }

            else ->
                state.filteredRepositories.forEach { repo ->
                    key(repo.id) { DeveloperRepoCard(profile.login, repo) { onAction(DeveloperProfileAction.OnToggleFavorite(repo)) } }
                }
        }
    }
}

@Composable
private fun ProfileCard(profile: DeveloperProfile) {
    Section(surface().innerPadding(20, 20).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(16.px).toAttrs()) {
            Picture(profile.avatarUrl, 80, Modifier.backgroundColor(Palette.SurfaceContainerHigh.value()))
            Div(Modifier.minWidth(0.px).toAttrs()) {
                Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
                    KomiText(profile.name ?: profile.login, role = TextRole.CardTitle, maxLines = 1, ellipsis = true, tag = "h2")
                    if (profile.isOrganization) OrganizationPill()
                }
                KomiText("@${profile.login}", role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true)
            }
        }
        profile.bio?.takeIf { it.isNotBlank() }?.let { Bio(it) }
        TagElement<HTMLElement>("dl", Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).margin(top = 16.px, bottom = 0.px).toAttrs()) {
            Metric(profile.publicRepos, Texts.profile_repos)
            MetricDivider()
            Metric(profile.followers, Texts.followers)
            MetricDivider()
            Metric(profile.following, Texts.following)
        }
    }
}

@Composable
private fun OrganizationPill() {
    Div(TonalBadgeStyle.toModifier().classNames("strong").padding(topBottom = 2.px, leftRight = 8.px).flexShrink(0).toAttrs()) {
        KomiText(stringResource(Texts.dev_profile_org_badge), role = TextRole.Overline)
    }
}

/** The mentions of a bio lead to their profiles. */
@Composable
private fun Bio(bio: String) {
    val parts = remember(bio) { bioParts(bio) }
    P(
        Modifier
            .classNames(TextRole.Body.cssClass)
            .margin(top = 12.px)
            .color(Palette.OnSurfaceVariant.value())
            .lines(5)
            .whiteSpace(WhiteSpace.PreWrap)
            .toAttrs(),
    ) {
        // As in KomiText: the box that counts the lines doesn't trim the last one
        Span(Modifier.display(DisplayStyle.Block).styleModifier { property("text-box", "trim-both text") }.toAttrs()) {
            parts.forEach { part ->
                val login = part.login
                if (login == null) {
                    Text(part.text)
                } else {
                    SiteLink(
                        SiteRoutes.developer(login),
                        Modifier.display(DisplayStyle.Inline).color(Palette.Primary.value()).fontWeight(FontWeight.SemiBold),
                    ) { Text(part.text) }
                }
            }
        }
    }
}

@Composable
private fun Metric(
    count: Int,
    label: TextKey,
) {
    Div(
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.ColumnReverse)
            .alignItems(AlignItems.Center)
            .gap(2.px)
            .padding(topBottom = 4.px)
            .flex(1, 1, 0.px)
            .minWidth(0.px)
            .toAttrs(),
    ) {
        KomiText(stringResource(label), role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1, tag = "dt")
        KomiText(formatCount(count), Modifier.margin(0.px), role = TextRole.CardTitle, maxLines = 1, tag = "dd")
    }
}

@Composable
private fun MetricDivider() {
    Div(Modifier.width(1.px).height(28.px).backgroundColor(Palette.Divider.value()).ariaHidden().toAttrs())
}

@CssLayer("component-styles")
val IdentityChipStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .gap(6.px)
                .maxWidth(100.percent)
                .padding(topBottom = 5.px, leftRight = 11.px)
                .border(1.px, LineStyle.Solid, Palette.Divider.value())
                .backgroundColor(Palette.SurfaceContainerHigh.value())
        }
        cssRule(":is(a)") {
            Modifier
                .border { color(Palette.Primary.value().faded(40)) }
                .color(Palette.Primary.value())
                .backgroundColor(Palette.PrimaryTint.value())
        }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
private fun IdentityCard(profile: DeveloperProfile) {
    val company = profile.companyLink
    val location = profile.location?.takeIf { it.isNotBlank() }
    val blog = profile.blogLink
    val twitter = profile.twitterLink
    if (company == null && location == null && blog == null && twitter == null) return

    Div(surface().display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).gap(8.px).innerPadding(14, 14).toAttrs()) {
        company?.let { IdentityChip(Icons.Filled.Business, it) }
        location?.let { IdentityChip(Icons.Filled.LocationOn, IdentityLink(it)) }
        blog?.let { IdentityChip(Icons.Filled.Link, it) }
        twitter?.let { IdentityChip(Icons.Filled.Tag, it) }
    }
}

@Composable
private fun IdentityChip(
    icon: IconData,
    link: IdentityLink,
) {
    val style = IdentityChipStyle.toModifier()
    val login = link.login
    val url = link.url
    val content = @Composable {
        KomiIcon(icon, Modifier.thenIf(login == null && url == null) { Modifier.color(Palette.OnSurfaceVariant.value()) }, 14.px)
        KomiText(link.text, role = TextRole.LabelSmall, maxLines = 1, ellipsis = true)
    }
    when {
        login != null -> SiteLink(SiteRoutes.developer(login), style.then(RippleStyle.toModifier())) { content() }
        url != null -> ExternalLink(url, style.then(RippleStyle.toModifier())) { content() }
        else -> Div(style.toAttrs()) { content() }
    }
}

@CssLayer("component-styles")
val FilterPillStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .alignItems(AlignItems.Center)
                .justifyContent(JustifyContent.Center)
                .flexShrink(0)
                .padding(topBottom = 10.px, leftRight = 14.px)
                .color(Palette.OnSurface.value())
                .backgroundColor(Palette.SurfaceContainerHigh.value())
                .transition(*Motion.FastEffects.on("background-color", "color"))
        }
        cssRule("[aria-pressed=true]") { Modifier.color(Palette.OnPrimary.value()).backgroundColor(Palette.Primary.value()) }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
private fun RepoControls(
    state: DeveloperProfileState,
    onAction: (DeveloperProfileAction) -> Unit,
) {
    val shown = state.filteredRepositories.size
    val total = state.repositories.size
    KomiTextField(
        state.searchQuery,
        { onAction(DeveloperProfileAction.OnSearchQueryChange(it)) },
        placeholder = stringResource(Texts.search_repositories),
        leadingIcon = Icons.Rounded.Search,
        onClear = { onAction(DeveloperProfileAction.OnSearchQueryChange("")) },
    )
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
        Div(
            Modifier
                .display(DisplayStyle.Flex)
                .gap(8.px)
                .flex(1, 1, 0.px)
                .minWidth(0.px)
                .overflow { x(Overflow.Auto) }
                .styleModifier { property("scrollbar-width", "none") } // no type for `scrollbar-width`
                .toAttrs(),
        ) {
            // A browser installs nothing: it has no "Installed"
            (RepoFilterType.entries - RepoFilterType.INSTALLED).forEach { filter ->
                PlainButton(
                    { onAction(DeveloperProfileAction.OnFilterChange(filter)) },
                    FilterPillStyle.toModifier().then(RippleStyle.toModifier()).ariaPressed(filter == state.currentFilter),
                ) { KomiText(stringResource(filter.labelText), role = TextRole.LabelSmall, maxLines = 1) }
            }
        }
        val sorts =
            RepoSortType.entries.map { sort ->
                MenuItem(stringResource(sort.labelText), selected = sort == state.currentSort) { onAction(DeveloperProfileAction.OnSortChange(sort)) }
            }
        Dropdown(sorts) { open ->
            PlainButton(
                open,
                FilterPillStyle.toModifier().then(RippleStyle.toModifier()).size(40.px).padding(0.px).ariaLabel(stringResource(Texts.sort)),
            ) { KomiIcon(Icons.AutoMirrored.Filled.Sort, size = 18.px) }
        }
    }
    KomiText(
        if (shown == total) {
            "$shown ${stringResource(if (shown == 1) Texts.repository_singular else Texts.repositories)}"
        } else {
            stringResource(Texts.showing_x_of_y_repositories, shown, total)
        },
        Modifier.role("status"),
        color = Palette.OnSurfaceVariant.value(),
        maxLines = 1,
    )
}

@Composable
private fun DeveloperRepoCard(
    owner: String,
    repo: DeveloperRepository,
    onToggleFavorite: () -> Unit,
) {
    val released = repo.latestReleaseAt
    val date = released ?: repo.updatedAt
    val ago = relativeLong(date)?.let { stringResource(it) } ?: date
    Article(surface().then(pressable()).innerPadding(14, 14).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                H3 {
                    SiteLink(SiteRoutes.repo(owner, repo.name), CoverLinkStyle.toModifier()) {
                        KomiText(repo.name, role = TextRole.CardTitle, maxLines = 1, ellipsis = true, tag = "span")
                    }
                }
                KomiText(
                    stringResource(if (released != null) Texts.released_on_date else Texts.updated_on_date, ago).replaceFirstChar { it.uppercase() },
                    role = TextRole.Caption,
                    color = Palette.OnSurfaceVariant.value(),
                    maxLines = 1,
                    ellipsis = true,
                )
            }
            FavoriteToggle(repo.isFavorite, onToggleFavorite, OverCoverLink, soft = true)
        }
        repo.description?.takeIf { it.isNotBlank() }?.let {
            KomiText(it, Modifier.margin(top = 8.px), color = Palette.OnSurfaceVariant.value(), maxLines = 2, ellipsis = true, tag = "p")
        }
        Div(Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).gap(6.px).margin(top = 10.px).toAttrs()) {
            if (repo.stargazersCount > 0) RepoFact(Icons.Outlined.StarOutline, formatCount(repo.stargazersCount))
            if (repo.forksCount > 0) RepoFact(Icons.AutoMirrored.Outlined.CallSplit, formatCount(repo.forksCount))
            if (repo.openIssuesCount > 0) RepoFact(Icons.Outlined.WarningAmber, formatCount(repo.openIssuesCount))
            repo.language?.takeIf { it.isNotBlank() }?.let { RepoFact(Icons.Outlined.Code, it) }
        }
        if (repo.hasInstallableAssets || repo.hasReleases) {
            Div(Modifier.display(DisplayStyle.Flex).margin(top = 10.px).toAttrs()) {
                TonalBadge(
                    repo.latestVersion ?: stringResource(Texts.has_release),
                    Modifier.padding(topBottom = 4.px, leftRight = 10.px),
                    strong = !repo.hasInstallableAssets,
                )
            }
        }
    }
}

@Composable
private fun RepoFact(
    icon: IconData,
    label: String,
) {
    KomiChip(label, small = true, icon = icon, iconSize = 13, iconColor = Palette.OnSurfaceVariant.value())
}
