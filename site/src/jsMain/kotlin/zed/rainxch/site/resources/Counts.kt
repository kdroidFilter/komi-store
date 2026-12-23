package zed.rainxch.site.resources

import androidx.compose.runtime.Composable
import zed.rainxch.core.presentation.utils.shortCount

@Composable
fun formatCount(count: Int): String = shortCount(count.toLong())?.let { stringResource(it) } ?: count.toString()
