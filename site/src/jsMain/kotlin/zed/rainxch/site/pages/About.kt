package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyItems
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Code
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Section
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ContentWidthStyle
import zed.rainxch.site.components.ExternalLink
import zed.rainxch.site.components.HoverVeilStyle
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiLinkButton
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LookDivider
import zed.rainxch.site.components.Picture
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.SiteLink
import zed.rainxch.site.components.icon
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.pressable
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.BrandIcons
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.faded
import zed.rainxch.tweaks.presentation.appinfo.AppInfoViewModel
import zed.rainxch.tweaks.presentation.utils.Constants

/** `AppInfoRoot` in the app. */
@Page
@Composable
fun AboutPage() {
    val viewModel = siteViewModel<AppInfoViewModel>()
    val state by viewModel.state.collectAsState()
    val title = stringResource(Texts.tweaks_entry_app_info)

    Screen(title = "$title | Komi Store", topBar = { KomiTopBar(title, backTo = SiteRoutes.TWEAKS) }, screentone = true) {
        Div(ContentWidthStyle.toModifier().padding(top = 4.px, leftRight = 16.px, bottom = 28.px).toAttrs()) {
            IdentityCard(state.versionName)
            KomiText(stringResource(Texts.tweaks_app_info_community_section), Modifier.margin(top = 20.px, bottom = 8.px), TextRole.SectionTitle, tag = "h2")
            CommunityCard()
            Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(8.px).margin(top = 20.px).toAttrs()) {
                ActionRow(SiteRoutes.LICENSES, Icons.Outlined.Code, Texts.tweaks_app_info_licenses_title, Texts.tweaks_app_info_licenses_subtitle)
                ActionRow(
                    Constants.PRIVACY_POLICY_URL,
                    Icons.Outlined.Description,
                    Texts.tweaks_app_info_privacy_policy_title,
                    Texts.tweaks_app_info_privacy_policy_subtitle,
                )
                ActionRow(
                    Constants.SOURCE_CODE_URL,
                    Icons.AutoMirrored.Outlined.OpenInNew,
                    Texts.tweaks_app_info_source_code_title,
                    Texts.tweaks_app_info_source_code_subtitle,
                )
            }
        }
    }
}

@Composable
private fun IdentityCard(version: String) {
    Section(surface().display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(16.px).innerPadding(16, 16).toAttrs()) {
        Picture(BasePath.prependTo("/app_icon.png"), 56)
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(2.px).flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            KomiText(stringResource(Texts.tweaks_app_info_app_name), role = TextRole.SectionTitle, tag = "h2")
            KomiText(version.ifBlank { "—" }, role = TextRole.Mono, color = Palette.OnSurfaceVariant.value())
            KomiText(stringResource(Texts.tweaks_app_info_tagline), Modifier.margin(top = 6.px), color = Palette.OnSurfaceVariant.value(), tag = "p")
        }
    }
}

@Composable
private fun CommunityCard() {
    Section(surface().innerPadding(16, 16).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).toAttrs()) {
            KomiText(stringResource(Texts.tweaks_app_info_community_title), Modifier.flex(1, 1, 0.px), TextRole.SectionTitle, tag = "h3")
            KomiText(stringResource(Texts.tweaks_app_info_community_subtitle), role = TextRole.Overline, color = Palette.OnSurfaceVariant.value())
        }
        Div(
            Modifier
                .display(DisplayStyle.Grid)
                .gridTemplateColumns { repeat(3) { minmax(0.px, 1.fr) } }
                .gap(10.px)
                .margin(top = 14.px, bottom = 16.px)
                .toAttrs(),
        ) {
            SocialTile("Telegram", BrandIcons.Telegram, Constants.TELEGRAM_URL)
            SocialTile("Discord", BrandIcons.Discord, Constants.DISCORD_URL)
            SocialTile("Mastodon", BrandIcons.Mastodon, Constants.MASTODON_URL)
            SocialTile("Reddit", BrandIcons.Reddit, Constants.REDDIT_URL)
            SocialTile("GitHub", BrandIcons.Github, Constants.GITHUB_ORG_URL)
            SocialTile(stringResource(Texts.tweaks_app_info_website), Icons.Outlined.Language, Constants.WEBSITE_URL)
        }
        LookDivider()
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).margin(top = 14.px).toAttrs()) {
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                KomiText(stringResource(Texts.tweaks_app_info_community_business_title), role = TextRole.CardTitle, tag = "h3")
                KomiText(stringResource(Texts.tweaks_app_info_community_business_subtitle), color = Palette.OnSurfaceVariant.value(), tag = "p")
            }
            KomiLinkButton(
                Constants.BUSINESS_EMAIL,
                stringResource(Texts.tweaks_app_info_community_business_cta),
                size = ButtonSize.Sm,
                external = true,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            )
        }
    }
}

val SocialTileStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .alignItems(AlignItems.Center)
                .gap(6.px)
                .minWidth(0.px)
                .padding(topBottom = 13.px, leftRight = 7.px)
                .border(1.px, LineStyle.Solid, Palette.Primary.value().faded(35))
                .backgroundColor(Palette.Primary.value().faded(14))
        }
        classic { Modifier.borderRadius(16.px) }
    }

val IconTileStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Grid).placeItems(AlignItems.Center, JustifyItems.Center).flexShrink(0).color(Palette.Primary.value()) }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
private fun SocialTile(
    label: String,
    icon: IconData,
    url: String,
) {
    ExternalLink(url, SocialTileStyle.toModifier().then(RippleStyle.toModifier()).then(HoverVeilStyle.toModifier())) {
        Div(IconTileStyle.toModifier().size(36.px).backgroundColor(Palette.Primary.value().faded(22)).toAttrs()) { KomiIcon(icon, size = 20.px) }
        KomiText(label, Modifier.maxWidth(100.percent), TextRole.LabelSmall, Palette.OnSurface.value(), maxLines = 1, ellipsis = true)
    }
}

@Composable
private fun ActionRow(
    href: String,
    icon: IconData,
    title: TextKey,
    subtitle: TextKey,
) {
    val style = surface().then(pressable()).display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).innerPadding(14, 16)
    val content = @Composable {
        Div(IconTileStyle.toModifier().size(40.px).backgroundColor(Palette.Primary.value().faded(14)).toAttrs()) { KomiIcon(icon, size = 22.px) }
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(2.px).flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            KomiText(stringResource(title), role = TextRole.ItemTitle, maxLines = 1, ellipsis = true)
            KomiText(stringResource(subtitle), color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true)
        }
        KomiIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, Modifier.color(Palette.OnSurfaceVariant.value()))
    }
    if ("://" in href) ExternalLink(href, style) { content() } else SiteLink(href, style) { content() }
}
