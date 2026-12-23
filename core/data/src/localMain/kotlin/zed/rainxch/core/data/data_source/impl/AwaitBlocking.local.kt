package zed.rainxch.core.data.data_source.impl

import kotlinx.coroutines.runBlocking

internal actual fun <T> awaitBlocking(
    known: T,
    block: suspend () -> T,
): T = runBlocking { block() }
