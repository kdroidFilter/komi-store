package zed.rainxch.core.presentation.utils

import androidx.compose.runtime.Composable
import zed.rainxch.core.presentation.texts.stringResource

@Composable
fun formatReleasedAgo(isoInstant: String?): String? = releasedAgo(isoInstant)?.let { stringResource(it) }

@Composable
fun formatRelativeLong(isoInstant: String): String = relativeLong(isoInstant)?.let { stringResource(it) } ?: isoInstant

@Composable
fun formatLastChecked(timestamp: Long): String = stringResource(lastChecked(timestamp))
