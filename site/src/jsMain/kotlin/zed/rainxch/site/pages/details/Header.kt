package zed.rainxch.site.pages.details

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.css.TextTransform
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import zed.rainxch.core.domain.model.account.github.GithubRepoSummary
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.domain.utils.PlatformRelease
import zed.rainxch.core.domain.utils.VersionMath
import zed.rainxch.core.domain.utils.assetPlatformOf
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.daysSinceIso
import zed.rainxch.core.presentation.utils.formatFileSize
import zed.rainxch.core.presentation.utils.formatIsoDateOrRaw
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.core.presentation.utils.releasedAgo
import zed.rainxch.details.presentation.DetailsAction
import zed.rainxch.details.presentation.DetailsState
import zed.rainxch.site.components.BorderWidth
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.ChipKind
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.FitText
import zed.rainxch.site.components.IconButtonSize
import zed.rainxch.site.components.KomiChip
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.SheetPlacement
import zed.rainxch.site.components.SiteLink
import zed.rainxch.site.components.SurfacePaper
import zed.rainxch.site.components.Tooltip
import zed.rainxch.site.components.cover
import zed.rainxch.site.components.hardShadow
import zed.rainxch.site.components.icon
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.Shapes
import zed.rainxch.site.theme.Spring
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.isManga
import zed.rainxch.site.theme.manga
import zed.rainxch.site.theme.on

val HeaderStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(12.px).innerPadding(16, 16) }
        // The room of the app's sticker
        manga { Modifier.margin(top = 12.px, right = 8.px) }
    }

val HeaderPopKeyframes = Keyframes { from { Modifier.scale(0.6) } }

/** The picture: a tilted frame in the Manga look, a cookie in the Classic one. */
val HeaderPictureStyle =
    CssStyle {
        base { Modifier.flexShrink(0).backgroundColor(Palette.SurfaceContainerHigh.value()) }
        cssRule(" > img") { Modifier.display(DisplayStyle.Block).size(100.percent).objectFit(ObjectFit.Cover) }
        manga { Modifier.position(Position.Relative).size(84.px).rotate((-3).deg).hardShadow("4px") }
        manga("::after") { Modifier.content("").cover().border(3.px, LineStyle.Solid, Palette.Outline.value()) }
        classic {
            Modifier
                .size(80.px)
                .styleModifier { property("clip-path", Shapes.COOKIE_4) }
                .animation(HeaderPopKeyframes.toAnimation(Motion.Bouncy.duration, Motion.Bouncy.animationEasing))
        }
    }

/** `AppHeader` */
@Composable
internal fun DetailsHeader(
    state: DetailsState,
    repository: GithubRepoSummary,
    onAction: (DetailsAction) -> Unit,
) {
    val manga = isManga()
    val owner = state.userProfile?.login ?: repository.owner.login
    Header(surface(paper = SurfacePaper.Tinted, screentone = true).then(HeaderStyle.toModifier()).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(16.px).toAttrs()) {
            Div(HeaderPictureStyle.toModifier().toAttrs()) { Img(state.userProfile?.avatarUrl ?: repository.owner.avatarUrl, "") }
            Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(4.px).flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                if (manga) OwnerLine(owner, state.isCurrentUserOwner)
                // Keeps the repository's own case
                FitText(repository.name, TextRole.DisplayEmphasized, 20, Modifier.color(Palette.OnSurface.value()).textTransform(TextTransform.None), "h1")
                if (!manga) OwnerLine(owner, state.isCurrentUserOwner)
                releasedAgo(repository.pushedAt?.takeIf(String::isNotBlank) ?: repository.updatedAt)?.let { LastPush(stringResource(it)) }
            }
        }
        KomiText(repository.description ?: stringResource(Texts.no_description), color = Palette.OnSurfaceVariant.value(), tag = "p")
        val appLabel = state.selectedAppLabel
        if (appLabel == null && !repository.isFork && state.platformReleases.isEmpty()) return@Header
        // Classic's chips already have the finger's margin around them
        Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).alignItems(AlignItems.FlexStart).gap(if (manga) 8.px else 0.px).toAttrs()) {
            appLabel?.let {
                KomiChip(it, kind = if (manga) ChipKind.Filter else ChipKind.Tonal, small = true, selected = true, icon = Icons.Filled.UnfoldMore) {
                    onAction(DetailsAction.ToggleVersionPicker)
                }
            }
            if (repository.isFork) KomiChip(stringResource(Texts.forked_repository), kind = ChipKind.Tonal, small = true, icon = Icons.AutoMirrored.Filled.CallSplit)
            if (state.platformReleases.isNotEmpty()) PlatformDock(state.platformReleases, state.devicePlatform) { onAction(DetailsAction.OnPlatformChipClick(it)) }
        }
    }
}

@Composable
private fun OwnerLine(
    owner: String,
    isMine: Boolean,
) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(4.px).toAttrs()) {
        SiteLink(SiteRoutes.developer(owner), CornerSmallStyle.toModifier().then(RippleStyle.toModifier()).minWidth(0.px)) {
            KomiText(owner, role = if (isManga()) TextRole.Overline else TextRole.Label, color = Palette.Primary.value(), maxLines = 1, ellipsis = true, tag = "span")
        }
        if (isMine) {
            val label = stringResource(Texts.self_owned_badge)
            Tooltip(label) { KomiIcon(Icons.Filled.Verified, Modifier.color(Palette.Primary.value()), 16.px, label) }
        }
    }
}

@Composable
private fun LastPush(ago: String) {
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(4.px).color(Palette.OnSurfaceVariant.value()).toAttrs()) {
        KomiIcon(Icons.Outlined.History, size = 14.px)
        KomiText(stringResource(Texts.details_last_push, ago), role = TextRole.Caption, maxLines = 1, ellipsis = true)
    }
}

val TileRiseKeyframes = Keyframes { from { Modifier.opacity(0).translateY(12.px) } }

private val TileCorners = Spring(stiffness = 800.0, damping = 0.6)

val PlatformDockStyle =
    CssStyle {
        base { Modifier.display(DisplayStyle.Flex).width(100.percent) }
        manga { Modifier.gap(8.px) }
        classic { Modifier.gap(2.px) }
    }

val PlatformTileStyle =
    CssStyle {
        base {
            Modifier
                .display(DisplayStyle.Flex)
                .flexDirection(FlexDirection.Column)
                .alignItems(AlignItems.Center)
                .gap(4.px)
                .flex(1, 1, 0.px)
                .minWidth(0.px)
                .maxWidth(96.px)
                .innerPadding(8)
                .backgroundColor(Palette.Surface.value())
                .color(Palette.OnSurfaceVariant.value())
        }
        cssRule(".stale") { Modifier.color(Palette.DisabledContent.value()) }
        cssRule(".device") { Modifier.flexGrow(1.25).maxWidth(120.px).backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
        manga { Modifier.setVariable(BorderWidth, 2.px).border(2.px, LineStyle.Solid, Palette.Outline.value()).hardShadow("2px") }
        classic {
            Modifier
                .borderRadius(8.px)
                .transition(*TileCorners.on("border-radius"))
                .animation(TileRiseKeyframes.toAnimation(Motion.Bouncy.duration, Motion.Bouncy.animationEasing, fillMode = AnimationFillMode.Backwards))
        }
        classic(":active") { Modifier.borderRadius(4.px) }
        // A pressed tile keeps the round ends of the group: 28 px are half its height
        classic(":first-child") { Modifier.borderRadius { topLeft(28.px); bottomLeft(28.px) } }
        classic(":last-child") { Modifier.borderRadius { topRight(28.px); bottomRight(28.px) } }
        classic(".device") { Modifier.borderRadius(28.px) }
    }

/** One tile per platform, with the version of its newest build, or its year when it is an old one. */
@Composable
private fun PlatformDock(
    releases: List<PlatformRelease>,
    device: DiscoveryPlatform,
    onClick: (DiscoveryPlatform) -> Unit,
) {
    Div(PlatformDockStyle.toModifier().toAttrs()) {
        releases.forEachIndexed { index, (platform, release) ->
            val stale = (daysSinceIso(release.publishedAt) ?: 0) > 365
            PlainButton(
                { onClick(platform) },
                PlatformTileStyle
                    .toModifier()
                    .then(RippleStyle.toModifier())
                    .thenIf(stale) { Modifier.classNames("stale") }
                    .thenIf(platform == device) { Modifier.classNames("device") }
                    .styleModifier { property("animation-delay", "${index * 50}ms") },
            ) {
                platform.icon?.let { KomiIcon(it, size = 20.px, label = platform.label) }
                val version = if (stale) release.publishedAt.take(4) else VersionMath.normalizeVersion(release.tagName).ifBlank { release.tagName }
                KomiText(version, Modifier.maxWidth(100.percent), TextRole.LabelSmall, maxLines = 1, ellipsis = true)
            }
        }
    }
}

/** The files of another platform, to open there: `PlatformHandoffSheet`. */
@Composable
internal fun PlatformHandoffSheet(
    handoff: PlatformRelease,
    onAction: (DetailsAction) -> Unit,
) {
    val (platform, release) = handoff
    KomiSheet({ onAction(DetailsAction.OnDismissPlatformHandoff) }, SheetPlacement.Bottom) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(10.px).padding(topBottom = 6.px).toAttrs()) {
            platform.icon?.let { KomiIcon(it, size = 22.px) }
            KomiText(stringResource(Texts.get_it_on_platform, platform.label), role = TextRole.CardTitle, tag = "h2")
        }
        KomiText("${release.tagName} · ${formatIsoDateOrRaw(release.publishedAt)}", color = Palette.OnSurfaceVariant.value())
        Ul(Modifier.listStyle(ListStyleType.None).margin(top = 12.px, leftRight = 0.px, bottom = 8.px).padding(0.px).toAttrs()) {
            release.assets.filter { assetPlatformOf(it.name) == platform }.forEachIndexed { index, asset ->
                Li {
                    if (index > 0) Divider()
                    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).padding(topBottom = 10.px).toAttrs()) {
                        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                            KomiText(asset.name, maxLines = 2)
                            KomiText(formatFileSize(asset.size), role = TextRole.Caption, color = Palette.OnSurfaceVariant.value())
                        }
                        KomiIconButton(
                            Icons.Filled.Share,
                            stringResource(Texts.share_link),
                            { onAction(DetailsAction.OnShareAssetLink(asset.downloadUrl)) },
                            variant = ButtonVariant.Text,
                            size = IconButtonSize.Sm,
                        )
                        KomiIconButton(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            stringResource(Texts.open_in_browser),
                            {},
                            variant = ButtonVariant.Text,
                            size = IconButtonSize.Sm,
                            href = asset.downloadUrl,
                        )
                    }
                }
            }
        }
    }
}
