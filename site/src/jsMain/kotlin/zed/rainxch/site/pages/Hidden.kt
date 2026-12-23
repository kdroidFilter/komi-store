package zed.rainxch.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.texts.getString
import zed.rainxch.site.components.ButtonSize
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.CenteredStyle
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiListContainer
import zed.rainxch.site.components.KomiListRow
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTopBar
import zed.rainxch.site.components.LoadingIndicator
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.Screen
import zed.rainxch.site.components.ToastTone
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.UnderBarHeightStyle
import zed.rainxch.site.navigation.SiteRoutes
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.tweaks.presentation.hidden.HiddenRepoUi
import zed.rainxch.tweaks.presentation.hidden.HiddenRepositoriesAction
import zed.rainxch.tweaks.presentation.hidden.HiddenRepositoriesEvent
import zed.rainxch.tweaks.presentation.hidden.HiddenRepositoriesViewModel

/** `HiddenRepositoriesRoot` in the app. */
@Page
@Composable
fun HiddenPage() {
    val viewModel = siteViewModel<HiddenRepositoriesViewModel>()
    val state by viewModel.state.collectAsState()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is HiddenRepositoriesEvent.Unhidden ->
                Toasts.show(getString(Texts.hidden_repositories_unhidden_snackbar, event.repoFullName), ToastTone.Info)
            HiddenRepositoriesEvent.UnhiddenAll -> Toasts.show(getString(Texts.hidden_repositories_unhidden_all_snackbar), ToastTone.Info)
            HiddenRepositoriesEvent.Failure -> Toasts.show(getString(Texts.hidden_repositories_unhide_failure), ToastTone.Danger)
        }
    }

    Screen(
        title = "${stringResource(Texts.hidden_repositories_title)} | Komi Store",
        topBar = { KomiTopBar(stringResource(Texts.hidden_repositories_title), backTo = SiteRoutes.TWEAKS) },
        screentone = true,
    ) {
        when {
            state.isLoading -> Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).toAttrs()) { LoadingIndicator() }
            state.items.isEmpty() ->
                Div(CenteredStyle.toModifier().then(UnderBarHeightStyle.toModifier()).classNames("large-bar").gap(8.px).padding(leftRight = 32.px).toAttrs()) {
                    KomiText(stringResource(Texts.hidden_repositories_empty_title), role = TextRole.SectionTitle, tag = "h2")
                    KomiText(
                        stringResource(Texts.hidden_repositories_empty_description),
                        color = Palette.OnSurfaceVariant.value(),
                        textAlign = TextAlign.Start,
                        tag = "p",
                    )
                }
            else -> HiddenList(state.items, viewModel::onAction)
        }
    }
}

@Composable
private fun HiddenList(
    items: List<HiddenRepoUi>,
    onAction: (HiddenRepositoriesAction) -> Unit,
) {
    Div(
        Modifier
            .position(Position.Relative)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(12.px)
            .padding(top = 12.px, leftRight = 16.px, bottom = 28.px)
            .toAttrs(),
    ) {
        KomiButton(
            { onAction(HiddenRepositoriesAction.OnUnhideAll) },
            stringResource(Texts.hidden_repositories_unhide_all),
            Modifier.alignSelf(AlignSelf.FlexEnd),
            ButtonVariant.Destructive,
            ButtonSize.Sm,
        )
        KomiListContainer {
            items.forEach { repo ->
                key(repo.repoId) {
                    KomiListRow(repo.repoName, repo.repoOwner) {
                        KomiButton(
                            { onAction(HiddenRepositoriesAction.OnUnhide(repo.repoId)) },
                            stringResource(Texts.hidden_repositories_unhide_action),
                            variant = ButtonVariant.Outline,
                            size = ButtonSize.Sm,
                        )
                    }
                }
            }
        }
    }
}
