package zed.rainxch.tweaks.presentation.mirror

import zed.rainxch.core.domain.model.mirror.MirrorConfig
import zed.rainxch.core.domain.model.mirror.MirrorPreference
import zed.rainxch.core.presentation.texts.TextKey

data class MirrorPickerState(
    val mirrors: List<MirrorConfig> = emptyList(),
    val measuredLatencies: Map<String, Int> = emptyMap(),
    val isMeasuringLatencies: Boolean = false,
    val preference: MirrorPreference = MirrorPreference.Direct,
    val isCustomDialogVisible: Boolean = false,
    val customDraft: String = "",
    val customDraftError: TextKey? = null,
    val isTesting: Boolean = false,
    val testResult: TestResult? = null,
    val isRefreshing: Boolean = false,
)
