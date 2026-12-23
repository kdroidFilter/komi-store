package zed.rainxch.core.presentation.utils

import androidx.compose.runtime.Composable
import zed.rainxch.core.domain.model.repository.FeedCategory
import zed.rainxch.core.presentation.texts.stringResource

@Composable
fun FeedCategory.toLabel(): String = stringResource(label)
