package net.ambitious.android.kuraban.feature.items.component

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** ダークテーマでも背景（surfaceContainer）から浮き、未選択のボタンが埋もれない色。 */
@Composable
internal fun itemRowColors(): ListItemColors =
  ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceBright)
