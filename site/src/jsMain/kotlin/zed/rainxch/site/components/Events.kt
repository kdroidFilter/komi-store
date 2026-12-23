package zed.rainxch.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.flow.Flow

/** `ObserveAsEvents` */
@Composable
fun <T> ObserveEvents(
    events: Flow<T>,
    onEvent: suspend (T) -> Unit,
) {
    val current by rememberUpdatedState(onEvent)
    LaunchedEffect(events) { events.collect { current(it) } }
}
