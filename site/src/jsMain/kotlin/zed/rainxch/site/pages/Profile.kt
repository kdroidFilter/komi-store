package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.rows
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.model.account.UserProfile
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.texts.getString
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.core.presentation.utils.shortCount
import zed.rainxch.profile.presentation.ProfileAction
import zed.rainxch.profile.presentation.ProfileEvent
import zed.rainxch.profile.presentation.ProfileState
import zed.rainxch.profile.presentation.ProfileViewModel
import zed.rainxch.profile.presentation.announcements.AnnouncementsViewModel
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.ContentWidthStyle
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiDrillRow
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiLinkButton
import zed.rainxch.site.components.KomiList
import zed.rainxch.site.components.KomiListRow
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SheetPlacement
import zed.rainxch.site.components.SiteLink
import zed.rainxch.site.components.ToastTone
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.icon
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.LocalAppStoreOwner
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

/** `ProfileRoot` in the app. */
@Page
@Composable
fun ProfilePage() {
    val viewModel = siteViewModel<ProfileViewModel>()
    val state by viewModel.state.collectAsState()
    val announcements = siteViewModel<AnnouncementsViewModel>(LocalAppStoreOwner.current)
    val unread by announcements.unreadCount.collectAsState()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            ProfileEvent.OnLogoutSuccessful -> Toasts.show(getString(Texts.logout_success), ToastTone.Success)
            is ProfileEvent.OnLogoutError -> Toasts.show(event.message, ToastTone.Danger)
        }
    }

    Screen(
        title = "${stringResource(Texts.profile_title)} | Komi Store",
        topBar = { KomiTopBar(stringResource(Texts.profile_title)) },
    ) {
        Div(
            ContentWidthStyle
                .toModifier()
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .gap(8.px)
                .padding(top = 16.px, leftRight = 16.px, bottom = 48.px)
                .toAttrs(),
        ) {
            IdentityCard(state)
            Div(Modifier.height(if (state.isUserLoggedIn) 8.px else 0.px).toAttrs())
            ProfileSection(Texts.profile_section_library.takeIf { state.isUserLoggedIn }) {
                if (state.isUserLoggedIn) {
                    KomiDrillRow(stringResource(Texts.stars), stringResource(Texts.profile_stars_description), Icons.Outlined.Star, SiteRoutes.STARRED)
                }
                KomiDrillRow(stringResource(Texts.favourites), stringResource(Texts.profile_favourites_description), Icons.Outlined.Favorite, SiteRoutes.FAVOURITES)
                KomiDrillRow(
                    stringResource(Texts.recently_viewed),
                    stringResource(Texts.profile_recently_viewed_description),
                    Icons.Outlined.Schedule,
                    SiteRoutes.RECENTLY_VIEWED,
                )
            }
            ProfileSection(Texts.profile_section_updates) {
                KomiDrillRow(stringResource(Texts.whats_new_title), stringResource(Texts.whats_new_profile_description), Icons.Outlined.Campaign, SiteRoutes.WHATS_NEW)
                KomiDrillRow(
                    stringResource(Texts.announcements_title),
                    stringResource(Texts.announcements_profile_description),
                    Icons.Outlined.Notifications,
                    SiteRoutes.ANNOUNCEMENTS,
                    unread = unread > 0,
                )
            }
            ProfileSection(Texts.section_app_block) {
                KomiDrillRow(stringResource(Texts.tweaks_title), stringResource(Texts.profile_tweaks_description), Icons.Outlined.Tune, SiteRoutes.TWEAKS)
                KomiDrillRow(stringResource(Texts.profile_entry_about_title), stringResource(Texts.profile_entry_about_subtitle), Icons.Outlined.Info, SiteRoutes.ABOUT)
            }
            if (state.isUserLoggedIn) {
                ProfileSection(Texts.profile_section_account) {
                    KomiListRow(
                        stringResource(Texts.logout),
                        icon = Icons.AutoMirrored.Filled.Logout,
                        destructive = true,
                        onClick = { viewModel.onAction(ProfileAction.OnLogoutClick) },
                    )
                }
            }
        }
    }
    if (state.isLogoutDialogVisible) LogoutDialog(viewModel::onAction)
}

@Composable
private fun ProfileSection(
    title: TextKey?,
    rows: @Composable () -> Unit,
) {
    title?.let { KomiText(stringResource(it), role = TextRole.SectionTitle, tag = "h2") }
    KomiList(rows)
}

@Composable
private fun IdentityCard(state: ProfileState) {
    Div(
        surface()
            .innerPadding(20, 20)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(12.px)
            .toAttrs(),
    ) {
        if (state.isUserLoggedIn) SignedInIdentity(state.userProfile) else SignedOutIdentity()
    }
}

/** The square of the picture. */
@Composable
private fun PictureBox(content: @Composable () -> Unit) {
    Div(
        CornerSmallStyle
            .toModifier()
            .size(80.px)
            .flexShrink(0)
            .display(DisplayStyle.Grid)
            .placeItems(AlignItems.Center, JustifyItems.Center)
            .overflow(Overflow.Clip)
            .backgroundColor(Palette.SurfaceContainerHigh.value())
            .color(Palette.OnSurfaceVariant.value())
            .toAttrs(),
    ) { content() }
}

@Composable
private fun SignedOutIdentity() {
    Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
        PictureBox { KomiIcon(Icons.Filled.AccountCircle, size = 56.px) }
        KomiText(stringResource(Texts.profile_sign_in_title), Modifier.margin(top = 12.px), TextRole.SectionTitle, textAlign = TextAlign.Center, tag = "h2")
        KomiText(stringResource(Texts.profile_sign_in_description), color = Palette.OnSurfaceVariant.value(), textAlign = TextAlign.Center, tag = "p")
        KomiLinkButton(SiteRoutes.SIGN_IN, stringResource(Texts.profile_login), Modifier.margin(top = 12.px), size = ButtonSize.Lg, fullWidth = true)
    }
}

@Composable
private fun SignedInIdentity(profile: UserProfile?) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(16.px).toAttrs()) {
        PictureBox {
            if (profile == null) {
                KomiIcon(Icons.Filled.AccountCircle, size = 56.px)
            } else {
                Img(profile.imageUrl, alt = "", attrs = Modifier.size(100.percent).objectFit(ObjectFit.Cover).toAttrs())
            }
        }
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(2.px).toAttrs()) {
            if (profile == null) {
                Placeholder(55, 16)
                Placeholder(35, 12)
            } else {
                KomiText(profile.name.ifBlank { profile.username }, role = TextRole.CardTitle, maxLines = 1, ellipsis = true, tag = "h2")
                KomiText("@${profile.username}", role = TextRole.Caption, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true)
                profile.bio?.takeIf { it.isNotBlank() }?.let {
                    KomiText(it, Modifier.margin(top = 4.px), color = Palette.OnSurfaceVariant.value(), maxLines = 3, tag = "p")
                }
            }
        }
    }
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).margin(top = 16.px).toAttrs()) {
        val share = Modifier.flex(1, 1, 0.px).minWidth(0.px).padding(topBottom = 6.px)
        if (profile == null) {
            Div(share.toAttrs()) { Metric(null, Texts.profile_repos) }
        } else {
            SiteLink(SiteRoutes.developer(profile.username), share.then(CornerSmallStyle.toModifier()).then(RippleStyle.toModifier())) {
                Metric(profile.repositoryCount, Texts.profile_repos)
            }
        }
        listOf(profile?.followers to Texts.followers, profile?.following to Texts.following).forEach { (count, label) ->
            Div(Modifier.size(1.px, 28.px).backgroundColor(Palette.Divider.value()).toAttrs())
            Div(share.toAttrs()) { Metric(count, label) }
        }
    }
}

@Composable
private fun Placeholder(
    share: Int,
    height: Int,
) {
    Div(CornerSmallStyle.toModifier().size(share.percent, height.px).backgroundColor(Palette.SurfaceContainerHigh.value()).toAttrs())
}

@Composable
private fun Metric(
    value: Int?,
    label: TextKey,
) {
    KomiText(value?.let { count -> shortCount(count.toLong())?.let { stringResource(it) } ?: count.toString() } ?: "—", role = TextRole.CardTitle, maxLines = 1, textAlign = TextAlign.Center)
    KomiText(stringResource(label), Modifier.margin(top = 2.px), TextRole.Overline, Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true, textAlign = TextAlign.Center)
}

@Composable
private fun LogoutDialog(onAction: (ProfileAction) -> Unit) {
    KomiSheet(
        { onAction(ProfileAction.OnLogoutDismiss) },
        SheetPlacement.Center,
        stringResource(Texts.warning),
        footer = { close ->
            Div(Modifier.display(DisplayStyle.Flex).gap(8.px).toAttrs()) {
                KomiButton(close, stringResource(Texts.close), variant = ButtonVariant.Text)
                KomiButton({ onAction(ProfileAction.OnLogoutConfirmClick) }, stringResource(Texts.logout), variant = ButtonVariant.Destructive)
            }
        },
    ) {
        KomiText(stringResource(Texts.logout_confirmation), tag = "p")
        KomiText(stringResource(Texts.logout_revocation_note), Modifier.margin(top = 8.px), tag = "p")
    }
}
