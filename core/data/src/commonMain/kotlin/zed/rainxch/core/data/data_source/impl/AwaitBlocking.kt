package zed.rainxch.core.data.data_source.impl

/** Waits for [block] on the thread, where a thread can wait; else gives [known]. */
internal expect fun <T> awaitBlocking(
    known: T,
    block: suspend () -> T,
): T
