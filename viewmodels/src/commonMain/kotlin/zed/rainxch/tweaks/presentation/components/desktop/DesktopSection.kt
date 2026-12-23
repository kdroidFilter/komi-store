package zed.rainxch.tweaks.presentation.components.desktop

import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.tweaks.presentation.components.shell.TweaksDecorSlot

enum class DesktopSection(
    val slot: TweaksDecorSlot,
    val label: TextKey,
) {
    LOOK(TweaksDecorSlot.LookAndFeel, Texts.section_look_and_feel),
    CONNECTIVITY(TweaksDecorSlot.Connectivity, Texts.section_connectivity),
    PRIVACY(TweaksDecorSlot.PrivacyData, Texts.section_privacy_and_data),
    APP(TweaksDecorSlot.App, Texts.section_app_block),
}
