package zed.rainxch.site.resources

import androidx.compose.runtime.Composable
import zed.rainxch.core.presentation.utils.countText

@Composable
fun formatCount(count: Int): String = countText(count.toLong())?.let { stringResource(it) } ?: count.toString()
