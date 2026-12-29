package net.ambitious.android.kuraban.feature.items

import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.core.domain.model.StockFilter

/** 一覧の絞り込みを選ぶ、画面に浮かせて置くツールバー。 */
@Composable
internal fun StockFilterToolbar(
  selectedFilter: StockFilter,
  onFilterSelect: (StockFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  HorizontalFloatingToolbar(
    expanded = true,
    modifier = modifier,
    colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
  ) {
    SingleChoiceButtonGroup(
      options = StockFilter.entries,
      selectedOption = selectedFilter,
      onOptionSelect = onFilterSelect,
      optionLabel = { filter ->
        stringResource(
          when (filter) {
            StockFilter.ALL -> R.string.items_filter_all
            StockFilter.OUT_OF_STOCK_ONLY -> R.string.items_filter_out_of_stock_only
          },
        )
      },
    )
  }
}
