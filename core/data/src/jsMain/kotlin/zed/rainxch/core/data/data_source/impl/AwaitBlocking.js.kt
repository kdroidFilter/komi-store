package zed.rainxch.core.data.data_source.impl

internal actual fun <T> awaitBlocking(
    known: T,
    block: suspend () -> T,
): T = known
