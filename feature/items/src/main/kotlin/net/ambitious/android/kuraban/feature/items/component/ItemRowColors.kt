package net.ambitious.android.kuraban.feature.items.component

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * 一覧の行と、同じ見た目にする欄の色。
 *
 * 画面の背景の surfaceContainer に対してダークテーマでも明るく浮き、未選択のボタンが背景の色に埋もれない。
 */
@Composable
internal fun itemRowColors(): ListItemColors =
  ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceBright)
