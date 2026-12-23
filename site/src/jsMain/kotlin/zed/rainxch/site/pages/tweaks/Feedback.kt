package zed.rainxch.site.pages.tweaks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Background
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.functions.min
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.attributes.rows
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Text
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.core.presentation.texts.getString
import zed.rainxch.core.presentation.utils.label
import zed.rainxch.site.components.ButtonVariant
import zed.rainxch.site.components.KomiButton
import zed.rainxch.site.components.KomiIconButton
import zed.rainxch.site.components.KomiSheet
import zed.rainxch.site.components.KomiSwitch
import zed.rainxch.site.components.KomiText
import zed.rainxch.site.components.KomiTextField
import zed.rainxch.site.components.Modal
import zed.rainxch.site.components.ObserveEvents
import zed.rainxch.site.components.PlainButton
import zed.rainxch.site.components.RippleStyle
import zed.rainxch.site.components.SurfacePaper
import zed.rainxch.site.components.ToastTone
import zed.rainxch.site.components.Toasts
import zed.rainxch.site.components.ariaPressed
import zed.rainxch.site.components.innerPadding
import zed.rainxch.site.components.surface
import zed.rainxch.site.navigation.siteViewModel
import zed.rainxch.site.resources.Icons
import zed.rainxch.site.resources.stringResource
import zed.rainxch.site.theme.Motion
import zed.rainxch.site.theme.Palette
import zed.rainxch.site.theme.TextRole
import zed.rainxch.site.theme.WindowSize
import zed.rainxch.site.theme.classic
import zed.rainxch.site.theme.on
import zed.rainxch.tweaks.presentation.feedback.FeedbackAction
import zed.rainxch.tweaks.presentation.feedback.FeedbackEvent
import zed.rainxch.tweaks.presentation.feedback.FeedbackState
import zed.rainxch.tweaks.presentation.feedback.FeedbackViewModel
import zed.rainxch.tweaks.presentation.feedback.model.FeedbackCategory
import zed.rainxch.tweaks.presentation.feedback.model.FeedbackChannel
import zed.rainxch.tweaks.presentation.feedback.model.FeedbackTopic
import zed.rainxch.tweaks.presentation.feedback.model.summary

val FeedbackPanelStyle =
    CssStyle {
        base {
            Modifier
                .width(min(100.vw - 48.px, 560.px))
                .maxHeight(min(90.vh, 720.px))
                .padding(topBottom = 20.px, leftRight = 24.px)
                .overflow { y(Overflow.Auto) }
                .backgroundColor(Palette.Surface.value())
        }
        classic { Modifier.borderRadius(16.px) }
    }

/** `FeedbackBottomSheet` */
@Composable
fun FeedbackDialog(onDismiss: () -> Unit) {
    val viewModel = siteViewModel<FeedbackViewModel>()
    val state by viewModel.state.collectAsState()
    val dismiss = {
        viewModel.onAction(FeedbackAction.OnDismiss)
        onDismiss()
    }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is FeedbackEvent.OnSent -> {
                onDismiss()
                val thanks =
                    when (event.channel) {
                        FeedbackChannel.EMAIL -> Texts.feedback_send_success_email
                        FeedbackChannel.GITHUB -> Texts.feedback_send_success_github
                    }
                Toasts.show(getString(thanks), ToastTone.Success)
            }

            FeedbackEvent.OnSendError -> Toasts.show(getString(Texts.feedback_send_failed), ToastTone.Danger)
        }
    }

    if (WindowSize.isDesktop()) {
        Modal(dismiss, bottom = false) { close ->
            Div(FeedbackPanelStyle.toModifier().toAttrs()) { FeedbackForm(state, viewModel::onAction, close) }
        }
    } else {
        KomiSheet(dismiss) { close ->
            Div(Modifier.padding(leftRight = 20.px).toAttrs()) { FeedbackForm(state, viewModel::onAction, close) }
        }
    }
}

@Composable
private fun FeedbackForm(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    onClose: () -> Unit,
) {
    Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(16.px).padding(bottom = 24.px).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.SpaceBetween).toAttrs()) {
            KomiText(stringResource(Texts.feedback_title), role = TextRole.CardTitle, tag = "h2")
            KomiIconButton(Icons.Filled.Close, stringResource(Texts.feedback_close), onClose, variant = ButtonVariant.Text)
        }
        SectionLabel(Texts.feedback_field_title)
        KomiTextField(state.title, { onAction(FeedbackAction.OnTitleChange(it)) }, label = stringResource(Texts.feedback_field_title))
        SectionLabel(Texts.feedback_field_description, Modifier.margin(top = 4.px))
        LongField(state.description, Texts.feedback_field_description, rows = 4) { onAction(FeedbackAction.OnDescriptionChange(it)) }
        Options(Texts.feedback_category_label, FeedbackCategory.entries, state.category, { it.label }) { onAction(FeedbackAction.OnCategoryChange(it)) }
        Options(Texts.feedback_topic_label, FeedbackTopic.entries, state.topic, { it.label }) { onAction(FeedbackAction.OnTopicChange(it)) }
        CategoryFields(state, onAction)
        Diagnostics(state) { onAction(FeedbackAction.OnAttachDiagnosticsToggle) }
        Div(Modifier.display(DisplayStyle.Flex).gap(8.px).toAttrs()) {
            KomiButton(
                { onAction(FeedbackAction.OnSendViaGithub) },
                stringResource(Texts.feedback_send_via_github),
                Modifier.flex(1, 1, 0.px),
                ButtonVariant.Outline,
                enabled = state.canSend,
                loading = state.isSending,
            )
            KomiButton(
                { onAction(FeedbackAction.OnSendViaEmail) },
                stringResource(Texts.feedback_send_via_email),
                Modifier.flex(1, 1, 0.px),
                enabled = state.canSend,
                loading = state.isSending,
            )
        }
    }
}

@Composable
private fun SectionLabel(
    text: TextKey,
    modifier: Modifier = Modifier,
) {
    KomiText("${stringResource(text)} *", modifier, TextRole.LabelSmall, Palette.OnSurfaceVariant.value())
}

@Composable
private fun LongField(
    value: String,
    label: TextKey,
    rows: Int = 3,
    onChange: (String) -> Unit,
) {
    KomiTextField(value, onChange, label = stringResource(label), multiline = true, rows = rows)
}

/** The fields that go with the category. */
@Composable
private fun CategoryFields(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
) {
    if (state.category == FeedbackCategory.OTHER) return
    Div(Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(12.px).toAttrs()) {
        key(state.category) {
            when (state.category) {
                FeedbackCategory.BUG -> {
                    LongField(state.stepsToReproduce, Texts.feedback_field_steps) { onAction(FeedbackAction.OnStepsToReproduceChange(it)) }
                    LongField(state.expectedActual, Texts.feedback_field_expected_actual) { onAction(FeedbackAction.OnExpectedActualChange(it)) }
                }

                FeedbackCategory.FEATURE_REQUEST -> {
                    LongField(state.useCase, Texts.feedback_field_use_case) { onAction(FeedbackAction.OnUseCaseChange(it)) }
                    LongField(state.proposedSolution, Texts.feedback_field_proposed_solution) { onAction(FeedbackAction.OnProposedSolutionChange(it)) }
                }

                FeedbackCategory.CHANGE_REQUEST -> {
                    LongField(state.currentBehaviour, Texts.feedback_field_current_behaviour) { onAction(FeedbackAction.OnCurrentBehaviourChange(it)) }
                    LongField(state.desiredBehaviour, Texts.feedback_field_desired_behaviour) { onAction(FeedbackAction.OnDesiredBehaviourChange(it)) }
                }

                FeedbackCategory.OTHER -> Unit
            }
        }
    }
}

val FeedbackPillStyle =
    CssStyle {
        base {
            Modifier
                .padding(topBottom = 10.px, leftRight = 14.px)
                .backgroundColor(Palette.SurfaceContainerHigh.value())
                .color(Palette.OnSurface.value())
                .transition(*Motion.FastEffects.on("background-color", "color"))
        }
        cssRule("[aria-pressed=true]") { Modifier.backgroundColor(Palette.Primary.value()).color(Palette.OnPrimary.value()) }
        classic { Modifier.borderRadius(12.px) }
    }

@Composable
private fun <T> Options(
    title: TextKey,
    options: List<T>,
    selected: T,
    label: (T) -> TextKey,
    onSelect: (T) -> Unit,
) {
    Div(Modifier.role("group").ariaLabel(stringResource(title)).toAttrs()) {
        KomiText(stringResource(title), role = TextRole.Overline, color = Palette.OnSurfaceVariant.value())
        Div(Modifier.display(DisplayStyle.Flex).flexWrap(FlexWrap.Wrap).gap(8.px).margin(top = 8.px).toAttrs()) {
            options.forEach { option ->
                PlainButton({ onSelect(option) }, FeedbackPillStyle.toModifier().then(RippleStyle.toModifier()).ariaPressed(option == selected)) {
                    KomiText(stringResource(label(option)), role = TextRole.LabelSmall, tag = "span")
                }
            }
        }
    }
}

@Composable
private fun Diagnostics(
    state: FeedbackState,
    onToggle: () -> Unit,
) {
    Div(surface(paper = SurfacePaper.Background).innerPadding(16, 16).toAttrs()) {
        Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.SpaceBetween).toAttrs()) {
            Div {
                KomiText(stringResource(Texts.feedback_diagnostics_header), role = TextRole.CardTitle, tag = "h3")
                KomiText(stringResource(Texts.feedback_diagnostics_include), color = Palette.OnSurfaceVariant.value())
            }
            KomiSwitch(state.attachDiagnostics, { onToggle() }, stringResource(Texts.feedback_diagnostics_include))
        }
        state.diagnostics?.takeIf { state.attachDiagnostics }?.let {
            KomiText(it.summary(FeedbackChannel.GITHUB), Modifier.margin(top = 12.px), color = Palette.OnSurfaceVariant.value())
        }
    }
}
