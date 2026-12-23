package zed.rainxch.site.pages.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.model.account.github.GithubAsset
import zed.rainxch.core.domain.model.account.github.GithubRelease
import zed.rainxch.core.domain.model.account.github.isEffectivelyPreRelease
import zed.rainxch.core.domain.model.account.github.preReleaseLabel
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.domain.model.system.SystemArchitecture
import zed.rainxch.core.domain.utils.VersionMath
import zed.rainxch.core.domain.utils.assetPlatformOf
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.utils.formatFileSize
import zed.rainxch.core.presentation.utils.formatIsoDateOrRaw
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.details.domain.model.ReleaseCategory
import zed.rainxch.details.presentation.DetailsAction
import zed.rainxch.details.presentation.DetailsState
import zed.rainxch.details.presentation.utils.AssetSection
import zed.rainxch.details.presentation.utils.assetSections
import zed.rainxch.details.presentation.utils.extractArchitectureFromName
import zed.rainxch.details.presentation.utils.installButtonText
import zed.rainxch.details.presentation.utils.isExactArchitectureMatch
import zed.rainxch.details.presentation.utils.releaseLineLabel
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.ChipKind
import zed.rainxch.site.components.CircularProgress
import zed.rainxch.site.components.CornerSmallStyle
import zed.rainxch.site.components.CornerStyle
import zed.rainxch.site.components.Divider
import zed.rainxch.site.components.ExternalLink
import zed.rainxch.site.components.FrameStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiChip
import zed.rainxch.site.components.KomiDialog
import zed.rainxch.site.components.KomiIcon
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiSwitch
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.LinkStyle
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.SheetPlacement
import zed.rainxch.site.components.SurfaceElevation
import zed.rainxch.site.components.SurfacePaper
import zed.rainxch.site.components.animateItem
import zed.rainxch.site.components.icon
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole

/** What there is to download: the kind of release, its files, its version, and the button. */
@Composable
internal fun ReleaseSection(
    state: DetailsState,
    onAction: (DetailsAction) -> Unit,
) {
    when {
        state.releasesLoadFailed ->
            ReleasesCard {
                KomiIcon(Icons.Outlined.CloudOff, Modifier.color(Palette.OnSurfaceVariant.value()), 28.px)
                KomiText(stringResource(Texts.releases_load_failed), role = TextRole.CardTitle)
                KomiText(stringResource(Texts.releases_load_failed_description), color = Palette.OnSurfaceVariant.value(), textAlign = TextAlign.Center)
                KomiButton({ onAction(DetailsAction.RetryReleases) }, stringResource(Texts.retry), Modifier.margin(top = 4.px))
            }

        state.isRetryingReleases ->
            ReleasesCard {
                Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).toAttrs()) {
                    CircularProgress(20.px)
                    KomiText(stringResource(Texts.loading_releases), color = Palette.OnSurfaceVariant.value())
                }
            }

        state.allReleases.isEmpty() ->
            ReleasesCard {
                KomiIcon(Icons.Outlined.Inventory2, Modifier.color(Palette.OnSurfaceVariant.value()), 28.px)
                KomiText(stringResource(Texts.no_releases_published), role = TextRole.CardTitle)
            }

        else -> Releases(state, onAction)
    }
}

@Composable
private fun ReleasesCard(content: @Composable () -> Unit) {
    Div(
        surface(SurfaceElevation.Flat)
            .animateItem()
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .gap(8.px)
            .innerPadding(20, 16)
            .toAttrs(),
    ) { content() }
}

@Composable
private fun Releases(
    state: DetailsState,
    onAction: (DetailsAction) -> Unit,
) {
    Div(Modifier.animateItem().display(DisplayStyle.Flex).gap(8.px).overflow { x(Overflow.Auto) }.styleModifier { property("scrollbar-width", "none") }.toAttrs()) {
        ReleaseCategory.entries.forEachIndexed { index, category ->
            KomiChip(
                stringResource(category.label),
                kind = ChipKind.Filter,
                selected = category == state.selectedReleaseCategory,
                index = index,
            ) { onAction(DetailsAction.SelectReleaseCategory(category)) }
        }
    }
    val files = state.selectedRelease?.assets.orEmpty().filter { assetPlatformOf(it.name) != null }
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(6.px).toAttrs()) {
        Picker(
            stringResource(Texts.assets_title),
            state.primaryAsset?.name ?: stringResource(Texts.no_assets_selected),
            share = 0.65,
            enabled = state.installableAssets.isNotEmpty() || files.isNotEmpty(),
        ) { onAction(DetailsAction.ToggleReleaseAssetsPicker) }
        val release = state.selectedRelease
        val tag = release?.tagName
        Picker(
            stringResource(Texts.versions_title),
            when {
                tag == null -> stringResource(Texts.no_version_selected)
                state.selectedAppLabel != null -> VersionMath.normalizeVersion(tag).ifBlank { tag }
                else -> tag
            },
            share = 0.35,
            enabled = state.filteredReleases.isNotEmpty(),
            subtitle = (state.selectedAppLabel ?: release?.name)?.takeIf { it != tag },
        ) { onAction(DetailsAction.ToggleVersionPicker) }
    }
    if (state.newerReleasesLackDeviceBuild) {
        ReleaseHint(stringResource(Texts.newer_releases_no_build_for_device), emphasized = false) { onAction(DetailsAction.ToggleVersionPicker) }
    }
    DownloadButton(state)
    state.deviceBuildTarget?.takeUnless { state.selectedHasDeviceBuild }?.let {
        ReleaseHint(stringResource(Texts.go_to_version, it.tagName), emphasized = true) { onAction(DetailsAction.OnJumpToDeviceBuild) }
    }
    if (state.isReleaseSelectorVisible) FilesSheet(state, files, onAction)
    if (state.isVersionPickerVisible) VersionsSheet(state, onAction)
}

private val ReleaseCategory.label: TextKey
    get() =
        when (this) {
            ReleaseCategory.STABLE -> Texts.category_stable
            ReleaseCategory.PRE_RELEASE -> Texts.category_pre_release
            ReleaseCategory.ALL -> Texts.category_all
        }

/** The value chosen in a sheet, under its [label]. */
@Composable
private fun Picker(
    label: String,
    value: String,
    share: Double,
    enabled: Boolean,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(4.px).flexGrow(share).flexBasis(0.px).minWidth(0.px).toAttrs()) {
        KomiText(label, Modifier.padding(leftRight = 4.px), TextRole.Overline, Palette.Primary.value(), maxLines = 1)
        PlainButton(
            onClick,
            FrameStyle.toModifier().then(RippleStyle.toModifier()).display(DisplayStyle.Flex).alignItems(AlignItems.Center).minHeight(56.px).width(100.percent),
            enabled,
        ) {
            Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                KomiText(value, role = TextRole.Label, maxLines = 1, ellipsis = true)
                subtitle?.let { KomiText(it, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true) }
            }
            KomiIcon(Icons.Filled.UnfoldMore, Modifier.color(Palette.OnSurfaceVariant.value()), 18.px)
        }
    }
}

@Composable
private fun ReleaseHint(
    text: String,
    emphasized: Boolean,
    onClick: () -> Unit,
) {
    PlainButton(
        onClick,
        CornerSmallStyle
            .toModifier()
            .then(RippleStyle.toModifier())
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(6.px)
            .padding(topBottom = 6.px, leftRight = 4.px)
            .color(if (emphasized) Palette.Primary.value() else Palette.OnSurfaceVariant.value()),
    ) {
        KomiIcon(if (emphasized) Icons.AutoMirrored.Filled.ArrowForward else Icons.Outlined.Info, size = 16.px)
        KomiText(text, role = if (emphasized) TextRole.Label else TextRole.Body)
    }
}

/** The app installs, a page downloads: the button is a link to the file. */
@Composable
private fun DownloadButton(state: DetailsState) {
    val asset = state.primaryAsset
    val look =
        CornerStyle
            .toModifier()
            .then(RippleStyle.toModifier())
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .justifyContent(JustifyContent.Center)
            .gap(2.px)
            .height(56.px)
    val text = stringResource(state.installButtonText(enabled = asset != null))
    if (asset == null) {
        Div(look.backgroundColor(Palette.SurfaceContainerHigh.value()).color(Palette.DisabledContent.value()).toAttrs()) {
            KomiText(text, role = TextRole.ItemTitle, maxLines = 1, ellipsis = true)
        }
        return
    }
    A(asset.downloadUrl, LinkStyle.toModifier().then(look).backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(6.px).maxWidth(100.percent).toAttrs()) {
            KomiIcon(Icons.Filled.Download, size = 18.px)
            KomiText(text, role = TextRole.ItemTitle, maxLines = 1, ellipsis = true)
        }
        val architecture = extractArchitectureFromName(asset.name)
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(4.px).opacity(0.78).toAttrs()) {
            KomiText(
                listOfNotNull(architecture ?: state.systemArchitecture.takeIf { it != SystemArchitecture.UNKNOWN }?.name?.lowercase(), formatFileSize(asset.size)).joinToString("  ·  "),
                role = TextRole.Caption,
                maxLines = 1,
            )
            if (architecture != null && isExactArchitectureMatch(asset.name.lowercase(), state.systemArchitecture)) {
                KomiIcon(Icons.Filled.CheckCircle, size = 12.px, label = stringResource(Texts.architecture_compatible))
            }
        }
    }
}

@Composable
private fun FilesSheet(
    state: DetailsState,
    files: List<GithubAsset>,
    onAction: (DetailsAction) -> Unit,
) {
    var showInfo by remember { mutableStateOf(false) }
    KomiSheet({ onAction(DetailsAction.ToggleReleaseAssetsPicker) }, SheetPlacement.Bottom) { close ->
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).toAttrs()) {
            KomiText(stringResource(Texts.assets_title), Modifier.flex(1, 1, 0.px).padding(topBottom = 6.px), TextRole.CardTitle, tag = "h2")
            KomiIconButton(Icons.Outlined.Info, stringResource(Texts.icon_content_description_info), { showInfo = true }, variant = ButtonVariant.Text)
        }
        Div(FrameStyle.toModifier().display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).margin(topBottom = 8.px).toAttrs()) {
            val label = stringResource(Texts.show_all_platforms_label)
            KomiIcon(Icons.Outlined.Devices)
            KomiText(label, Modifier.flex(1, 1, 0.px))
            KomiSwitch(state.showAllPlatforms, { onAction(DetailsAction.OnToggleShowAllPlatforms(it)) }, label)
        }
        val installableIds = state.installableAssets.map { it.id }.toSet()
        val sections = remember(files, installableIds) { assetSections(files, installableIds) }
        val choose = { asset: GithubAsset ->
            close()
            onAction(DetailsAction.SelectDownloadAsset(asset))
        }
        Div(SheetListStyle.toModifier().gap(12.px).toAttrs()) {
            when {
                state.showAllPlatforms && sections.isNotEmpty() -> sections.forEach { FilesOfPlatform(it, installableIds, state.primaryAsset, choose) }
                state.installableAssets.isNotEmpty() -> state.installableAssets.forEach { FileRow(it, it.id == state.primaryAsset?.id, choose) }
                else -> KomiText(stringResource(Texts.no_assets_in_list), Modifier.padding(16.px), color = Palette.OnSurfaceVariant.value(), textAlign = TextAlign.Center)
            }
        }
    }
    if (showInfo) {
        KomiDialog(
            { showInfo = false },
            stringResource(Texts.multiple_assets_info_dialog_title),
            buttons = { close -> KomiButton(close, stringResource(Texts.close), variant = ButtonVariant.Text, size = ButtonSize.Sm) },
        ) { KomiText(stringResource(Texts.multiple_assets_info_dialog_text), color = Palette.OnSurfaceVariant.value(), tag = "p") }
    }
}

val SheetListStyle =
    CssStyle.base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .maxHeight(420.px)
            .padding(topBottom = 8.px)
            .overflow { y(Overflow.Auto) }
    }

@Composable
private fun FilesOfPlatform(
    section: AssetSection,
    installableIds: Set<Long>,
    selected: GithubAsset?,
    onChoose: (GithubAsset) -> Unit,
) {
    Div(surface(SurfaceElevation.Flat, if (section.isForDevice) SurfacePaper.Surface else SurfacePaper.Background).flexShrink(0).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(8.px).padding(topBottom = 10.px, leftRight = 16.px).toAttrs()) {
            KomiText(stringResource(section.label), Modifier.flex(1, 1, 0.px), TextRole.CardTitle, tag = "h3")
            KomiText(
                stringResource(if (section.isForDevice) Texts.section_chip_your_device else Texts.section_chip_for_transfer),
                CornerSmallStyle.toModifier().padding(topBottom = 3.px, leftRight = 8.px).backgroundColor(Palette.PrimaryContainer.value()),
                TextRole.LabelSmall,
                Palette.OnPrimaryContainer.value(),
            )
        }
        Divider(color = Palette.OutlineVariant.value(), modifier = Modifier.margin(leftRight = 12.px))
        section.assets.forEachIndexed { index, asset ->
            val installable = asset.id in installableIds
            if (index > 0) Divider(modifier = Modifier.margin(leftRight = 16.px))
            FileRow(asset, installable && asset.id == selected?.id, onChoose.takeIf { installable })
        }
    }
}

/** A file to choose for this device, or, without [onChoose], the link to one for another. */
@Composable
private fun FileRow(
    asset: GithubAsset,
    selected: Boolean,
    onChoose: ((GithubAsset) -> Unit)?,
) {
    val look =
        RippleStyle
            .toModifier()
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(8.px)
            .width(100.percent)
            .padding(topBottom = 12.px, leftRight = 16.px)
    val content = @Composable {
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            KomiText(asset.name, role = TextRole.ItemTitle, color = if (selected) Palette.Primary.value() else Palette.OnSurface.value(), maxLines = 2)
            KomiText(formatFileSize(asset.size), color = Palette.OnSurfaceVariant.value(), maxLines = 1)
        }
        if (selected) KomiIcon(Icons.Filled.CheckCircle, Modifier.color(Palette.Primary.value()), 20.px)
    }
    if (onChoose == null) ExternalLink(asset.downloadUrl, look) { content() } else PlainButton({ onChoose(asset) }, look) { content() }
}

@Composable
private fun VersionsSheet(
    state: DetailsState,
    onAction: (DetailsAction) -> Unit,
) {
    val lines = remember(state.filteredReleases, state.releaseLines) { state.filteredReleases.mapNotNull { state.releaseLines[it.id] }.distinct() }
    var line by remember(state.selectedRelease?.id, lines) { mutableStateOf(state.selectedRelease?.let { state.releaseLines[it.id] }?.takeIf { it in lines }) }
    val releases = if (line == null) state.filteredReleases else state.filteredReleases.filter { state.releaseLines[it.id] == line }
    KomiSheet({ onAction(DetailsAction.ToggleVersionPicker) }, SheetPlacement.Bottom) { close ->
        KomiText(stringResource(Texts.versions_title), Modifier.padding(topBottom = 6.px).margin(bottom = 8.px), TextRole.CardTitle, tag = "h2")
        if (lines.size > 1) {
            Div(Modifier.display(DisplayStyle.Flex).gap(6.px).padding(bottom = 8.px).overflow { x(Overflow.Auto) }.toAttrs()) {
                KomiChip(stringResource(Texts.category_all), kind = ChipKind.Filter, small = true, selected = line == null) { line = null }
                lines.forEachIndexed { index, it ->
                    KomiChip(releaseLineLabel(it, state.repository?.name.orEmpty()), kind = ChipKind.Filter, small = true, selected = line == it, index = index + 1) { line = it }
                }
            }
        }
        if (releases.isEmpty()) {
            KomiText(stringResource(Texts.not_available), Modifier.padding(topBottom = 16.px), color = Palette.OnSurfaceVariant.value())
            return@KomiSheet
        }
        val latest = releases.first().id
        val latestForDevice = releases.firstOrNull { it.id in state.deviceBuildReleaseIds }?.id
        Div(SheetListStyle.toModifier().toAttrs()) {
            releases.forEach { release ->
                VersionRow(
                    release,
                    state,
                    isLatest = release.id == latest,
                    latestFor = state.devicePlatform.takeIf { release.id == latestForDevice && latestForDevice != latest },
                ) {
                    close()
                    onAction(DetailsAction.SelectRelease(release))
                }
                Divider(1)
            }
        }
    }
}

@Composable
private fun VersionRow(
    release: GithubRelease,
    state: DetailsState,
    isLatest: Boolean,
    latestFor: DiscoveryPlatform?,
    onClick: () -> Unit,
) {
    val selected = release.id == state.selectedRelease?.id
    val hasBuild = state.deviceBuildReleaseIds.isEmpty() || release.id in state.deviceBuildReleaseIds
    PlainButton(
        onClick,
        RippleStyle
            .toModifier()
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(8.px)
            .flexShrink(0)
            .width(100.percent)
            .padding(topBottom = 12.px, leftRight = 4.px),
    ) {
        Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
            Div(Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).alignItems(AlignItems.Center).gap(8.px).toAttrs()) {
                val color = if (selected) Palette.Primary else if (hasBuild) Palette.OnSurface else Palette.OnSurfaceVariant
                KomiText(release.tagName, role = TextRole.ItemTitle, color = color.value())
                if (isLatest) VersionBadge(stringResource(Texts.latest_badge))
                latestFor?.let { VersionBadge(stringResource(Texts.latest_for_platform, it.label), TextRole.LabelSmall) }
                if (release.isEffectivelyPreRelease()) VersionBadge(release.preReleaseLabel() ?: stringResource(Texts.pre_release_badge))
            }
            release.name?.takeIf { it != release.tagName }?.let { KomiText(it, color = Palette.OnSurfaceVariant.value(), maxLines = 1, ellipsis = true) }
            val date = formatIsoDateOrRaw(release.publishedAt)
            KomiText(
                if (hasBuild) date else "$date · ${stringResource(Texts.no_build_for_this_device)}",
                role = TextRole.LabelSmall,
                color = Palette.OnSurfaceVariant.value(),
            )
        }
        val platforms = state.releasePlatforms[release.id].orEmpty()
        if (platforms.isNotEmpty()) {
            Div(Modifier.display(DisplayStyle.Flex).gap(4.px).toAttrs()) {
                platforms
                    .sortedWith(compareBy({ it != state.devicePlatform }, { DiscoveryPlatform.selectablePlatforms.indexOf(it) }))
                    .forEach { platform ->
                        val color = if (platform == state.devicePlatform) Palette.OnSurface else Palette.OnSurfaceVariant
                        platform.icon?.let { KomiIcon(it, Modifier.color(color.value()), 14.px, platform.label) }
                    }
            }
        }
        if (selected) KomiIcon(Icons.Filled.CheckCircle, Modifier.color(Palette.Primary.value()), 20.px)
    }
}

@Composable
private fun VersionBadge(
    text: String,
    role: TextRole = TextRole.Overline,
) {
    KomiText(
        text,
        CornerSmallStyle.toModifier().border(1.px, LineStyle.Solid, Palette.Primary.value()).padding(topBottom = 1.px, leftRight = 5.px),
        role,
        Palette.Primary.value(),
        maxLines = 1,
    )
}
