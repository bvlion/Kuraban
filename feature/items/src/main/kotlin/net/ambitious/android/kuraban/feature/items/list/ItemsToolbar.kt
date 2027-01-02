package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.core.domain.model.StockFilter
import net.ambitious.android.kuraban.feature.items.R
import net.ambitious.android.kuraban.feature.items.component.CLICKABLE_SPACING
import net.ambitious.android.kuraban.feature.items.component.SingleChoiceButtonGroup

@Composable
internal fun ItemsToolbar(
  selectedFilter: StockFilter,
  onFilterSelect: (StockFilter) -> Unit,
  onAddItemClick: () -> Unit,
  accountButton: @Composable () -> Unit,
  modifier: Modifier = Modifier,
) {
  HorizontalFloatingToolbar(
    expanded = true,
    floatingActionButton = {
      FloatingToolbarDefaults.VibrantFloatingActionButton(onClick = onAddItemClick) {
        Icon(
          painter = painterResource(R.drawable.ic_add),
          contentDescription = stringResource(R.string.items_add_item),
        )
      }
    },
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
    Spacer(modifier = Modifier.width(CLICKABLE_SPACING))
    accountButton()
  }
}
