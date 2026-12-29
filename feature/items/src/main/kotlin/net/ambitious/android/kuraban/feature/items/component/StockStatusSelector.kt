package net.ambitious.android.kuraban.feature.items.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.feature.items.R

/**
 * 商品1件の「あり」「なし」を選ぶボタン。
 *
 * @param contentDescriptionPrefix 読み上げで「あり」「なし」の前に付ける言葉。何のボタンかを伝える。
 */
@Composable
internal fun StockStatusSelector(
  contentDescriptionPrefix: String,
  selectedStatus: StockStatus,
  onStatusSelect: (StockStatus) -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  SingleChoiceButtonGroup(
    options = StockStatus.entries,
    selectedOption = selectedStatus,
    onOptionSelect = onStatusSelect,
    optionLabel = { status -> stockStatusLabel(status) },
    optionContentDescription = { status ->
      stringResource(
        R.string.items_stock_status_content_description,
        contentDescriptionPrefix,
        stockStatusLabel(status),
      )
    },
    optionColors = { status ->
      when (status) {
        StockStatus.IN_STOCK -> ToggleButtonDefaults.colors(
          checkedContainerColor = colorScheme.secondaryContainer,
          checkedContentColor = colorScheme.onSecondaryContainer,
        )
        // 切らした商品が目に留まるように「なし」だけを目立つ色にする
        StockStatus.OUT_OF_STOCK -> ToggleButtonDefaults.colors(
          checkedContainerColor = colorScheme.errorContainer,
          checkedContentColor = colorScheme.onErrorContainer,
        )
      }
    },
  )
}

@Composable
private fun stockStatusLabel(status: StockStatus): String =
  stringResource(
    when (status) {
      StockStatus.IN_STOCK -> R.string.items_stock_status_in_stock
      StockStatus.OUT_OF_STOCK -> R.string.items_stock_status_out_of_stock
    },
  )
