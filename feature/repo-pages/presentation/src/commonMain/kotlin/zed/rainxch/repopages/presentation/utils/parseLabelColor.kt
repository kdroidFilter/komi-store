package zed.rainxch.repopages.presentation.utils

import androidx.compose.ui.graphics.Color

internal fun parseLabelColor(hex: String): Color = Color(0xFF000000L or labelRgb(hex).toLong())
