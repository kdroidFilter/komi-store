package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.dom.ref
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import zed.rainxch.core.domain.model.announcement.Announcement
import zed.rainxch.core.domain.model.announcement.AnnouncementCategory
import zed.rainxch.core.domain.model.announcement.AnnouncementIconHint
import zed.rainxch.core.domain.model.announcement.AnnouncementSeverity
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.profile.presentation.announcements.AnnouncementsAction
import zed.rainxch.profile.presentation.announcements.AnnouncementsState
import zed.rainxch.profile.presentation.announcements.AnnouncementsViewModel
import zed.rainxch.profile.presentation.announcements.categoryLabel
import zed.rainxch.profile.presentation.announcements.severityLabel
import zed.rainxch.site.components.BorderWidth
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiSwitch
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.NativeResizeObserver
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.TonalBadgeStyle
import zed.rainxch.site.components.UnderBarHeightStyle
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.LocalAppStoreOwner
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.manga

private const val COLLAPSED_LINES = 4

/** `AnnouncementsScreen` in the app. */
@Page
@Composable
fun AnnouncementsPage() {
    val viewModel = siteViewModel<AnnouncementsViewModel>(LocalAppStoreOwner.current)
    val state by viewModel.state.collectAsState()
    val title = stringResource(Texts.announcements_title)
    // Opened at this address, the page is there before its announcements
    LaunchedEffect(state.items.isEmpty()) { viewModel.onAction(AnnouncementsAction.OnEnterScreen) }

    Screen(
        title = "$title | Komi Store",
        topBar = {
            KomiTopBar(
                title,
                compact = true,
                backTo = SiteRoutes.PROFILE,
                actions = {
                    KomiIconButton(
                        Icons.Rounded.Tune,
                        stringResource(Texts.announcements_open_mute_settings),
                        { viewModel.onAction(AnnouncementsAction.OnOpenMuteSheet) },
                    )
                },
            )
        },
    ) {
        val failed = stringResource(Texts.announcements_refresh_failed)
        if (state.items.isEmpty()) {
            Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).toAttrs()) {
                val text = if (state.refreshFailed) failed else stringResource(Texts.announcements_empty)
                KomiText(text, color = Palette.OnSurfaceVariant.value(), tag = "p")
            }
            return@Screen
        }
        Div(Modifier.position(Position.Relative).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(12.px).padding(16.px).toAttrs()) {
            if (state.refreshFailed) KomiText(failed, role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), tag = "p")
            state.items.forEach { announcement ->
                key(announcement.id) {
                    AnnouncementCard(
                        announcement,
                        isAcknowledged = announcement.id in state.acknowledgedIds,
                        isExpanded = announcement.id in state.expandedIds,
                        viewModel::onAction,
                    )
                }
            }
        }
    }
    if (state.isMuteSheetVisible) MuteSheet(state, viewModel::onAction)
}

/** The bar of the severity is under the border of the Manga look, which leaves one pixel of it. */
val AnnouncementStyle =
    CssStyle {
        base { Modifier.position(Position.Relative).overflow(Overflow.Clip) }
        cssRule("::before") {
            Modifier.content("").position(Position.Absolute).top(0.px).bottom(0.px).left(0.px).width(4.px).backgroundColor(Palette.Primary.value())
        }
        manga("::before") { Modifier.width(1.px) }
        cssRule(".critical::before") { Modifier.backgroundColor(Palette.Error.value()) }
    }

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    isAcknowledged: Boolean,
    isExpanded: Boolean,
    onAction: (AnnouncementsAction) -> Unit,
) {
    val critical = announcement.severity == AnnouncementSeverity.CRITICAL
    val background =
        when (announcement.severity) {
            AnnouncementSeverity.CRITICAL -> Palette.Error
            AnnouncementSeverity.IMPORTANT -> Palette.SurfaceContainerHigh
            AnnouncementSeverity.INFO -> Palette.Surface
        }
    Article(
        surface()
            .then(AnnouncementStyle.toModifier())
            .thenIf(critical) { Modifier.classNames("critical") }
            .backgroundColor(background.value())
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(8.px)
            .styleModifier { property("padding", "calc(16px - ${BorderWidth.value()}) calc(16px - ${BorderWidth.value()}) calc(16px - ${BorderWidth.value()}) calc(20px - ${BorderWidth.value()})") }
            .toAttrs(),
    ) {
        AnnouncementHeader(announcement, isAcknowledged)
        KomiText(announcement.title, role = TextRole.CardTitle, maxLines = 3, ellipsis = true, tag = "h2")
        AnnouncementBody(announcement.body, isExpanded) { onAction(AnnouncementsAction.OnToggleExpand(announcement.id)) }
        AnnouncementActions(announcement, isAcknowledged, onAction)
    }
}

@Composable
private fun AnnouncementHeader(
    announcement: Announcement,
    isAcknowledged: Boolean,
) {
    val accent = if (announcement.severity == AnnouncementSeverity.CRITICAL) Palette.Error else Palette.Primary
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
        KomiIcon(announcementIcon(announcement), Modifier.color(accent.value()), 20.px, stringResource(severityLabel(announcement.severity)))
        Div(TonalBadgeStyle.toModifier().padding(topBottom = 2.px, leftRight = 10.px).backgroundColor(Palette.SurfaceContainerHigh.value()).toAttrs()) {
            KomiText(stringResource(categoryLabel(announcement.category)), role = TextRole.Caption, color = Palette.OnSurfaceVariant.value())
        }
        if (isAcknowledged) {
            KomiIcon(Icons.Filled.CheckCircle, Modifier.color(Palette.Primary.value()).margin { left(autoLength) }, 16.px)
            KomiText(
                stringResource(Texts.announcements_acknowledged),
                Modifier.margin { left(12.px) },
                TextRole.Overline,
                Palette.Primary.value(),
            )
        }
    }
}

private fun announcementIcon(announcement: Announcement): IconData =
    when (announcement.iconHint) {
        AnnouncementIconHint.INFO -> Icons.Filled.Info
        AnnouncementIconHint.WARNING -> Icons.Filled.Warning
        AnnouncementIconHint.SECURITY -> Icons.Filled.Security
        AnnouncementIconHint.CELEBRATION, AnnouncementIconHint.CHANGE -> Icons.Filled.Campaign
        null ->
            when (announcement.severity) {
                AnnouncementSeverity.CRITICAL -> Icons.Filled.Security
                AnnouncementSeverity.IMPORTANT -> Icons.Filled.Warning
                AnnouncementSeverity.INFO -> Icons.Filled.Info
            }
    }

/** Cut after some lines, with a button to read the rest when there is one. */
@Composable
private fun AnnouncementBody(
    body: String,
    isExpanded: Boolean,
    onExpand: () -> Unit,
) {
    var overflows by remember(body) { mutableStateOf(false) }
    Div(
        Modifier.toAttrs {
            ref { element ->
                val observer =
                    NativeResizeObserver {
                        (element.firstElementChild as? HTMLElement)?.let { text -> overflows = text.scrollHeight > text.clientHeight + 1 }
                    }
                observer.observe(element)
                onDispose { observer.disconnect() }
            }
        },
    ) {
        key(isExpanded) { KomiText(body, maxLines = if (isExpanded) Int.MAX_VALUE else COLLAPSED_LINES, tag = "p") }
        if (!isExpanded && overflows) {
            Div(Modifier.margin(top = 4.px).toAttrs()) {
                KomiButton(onExpand, stringResource(Texts.announcements_read_more), variant = ButtonVariant.Text, size = ButtonSize.Sm)
            }
        }
    }
}

@Composable
private fun AnnouncementActions(
    announcement: Announcement,
    isAcknowledged: Boolean,
    onAction: (AnnouncementsAction) -> Unit,
) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
        if (!announcement.ctaUrl.isNullOrBlank()) {
            KomiButton(
                { onAction(AnnouncementsAction.OnCtaClick(announcement)) },
                announcement.ctaLabel?.takeIf { it.isNotBlank() } ?: stringResource(Texts.announcements_read_more),
                variant = ButtonVariant.Text,
                size = ButtonSize.Sm,
                leadingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            )
        }
        Div(Modifier.flexGrow(1).toAttrs())
        if (announcement.requiresAcknowledgment && !isAcknowledged) {
            KomiButton(
                { onAction(AnnouncementsAction.OnAcknowledgeClick(announcement)) },
                stringResource(Texts.announcements_acknowledge),
                variant = ButtonVariant.Text,
                size = ButtonSize.Sm,
            )
        } else if (announcement.dismissible) {
            KomiButton(
                { onAction(AnnouncementsAction.OnDismissClick(announcement)) },
                stringResource(Texts.dismiss),
                variant = ButtonVariant.Text,
                size = ButtonSize.Sm,
            )
        }
    }
}

/** `MuteSettingsBottomSheet` */
@Composable
private fun MuteSheet(
    state: AnnouncementsState,
    onAction: (AnnouncementsAction) -> Unit,
) {
    KomiSheet({ onAction(AnnouncementsAction.OnDismissMuteSheet) }) {
        Div(
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(8.px)
                .padding(top = 8.px, leftRight = 24.px, bottom = 32.px)
                .toAttrs(),
        ) {
            KomiText(stringResource(Texts.announcements_mute_settings_title), role = TextRole.CardTitle, tag = "h2")
            AnnouncementCategory.entries.forEach { category ->
                val label = stringResource(categoryLabel(category))
                val shown = !category.isMutable || category !in state.mutedCategories
                // The label of a button presses it
                Label(null, Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).toAttrs()) {
                    KomiText(label, Modifier.flex(1, 1, 0.px), tag = "span")
                    if (!category.isMutable) {
                        KomiIcon(Icons.Filled.Lock, Modifier.color(Palette.OnSurfaceVariant.value()), 16.px, stringResource(Texts.announcements_mute_locked))
                    }
                    KomiSwitch(shown, { onAction(AnnouncementsAction.OnToggleMute(category, muted = !it)) }, label, Modifier.margin(0.px), enabled = category.isMutable)
                }
            }
        }
    }
}
