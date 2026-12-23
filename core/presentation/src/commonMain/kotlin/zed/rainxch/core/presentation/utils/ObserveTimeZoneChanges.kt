package zed.rainxch.core.presentation.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
expect fun ObserveTimeZoneChanges()

@Composable
fun rememberTimeZoneRevision(): Int {
    val revision by TimeZoneChangeSignal.revision.collectAsState()
    return revision
}
