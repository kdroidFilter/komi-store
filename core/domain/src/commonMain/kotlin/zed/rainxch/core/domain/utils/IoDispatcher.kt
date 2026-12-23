package zed.rainxch.core.domain.utils

import kotlinx.coroutines.CoroutineDispatcher

/** `Dispatchers.IO`, which the browser does not have. */
expect val ioDispatcher: CoroutineDispatcher
