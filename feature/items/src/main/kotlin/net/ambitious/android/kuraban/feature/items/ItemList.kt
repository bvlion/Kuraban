package net.ambitious.android.kuraban.feature.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus

private val ListPadding = 16.dp

@Composable
internal fun ItemList(
  items: List<Item>,
  onStockStatusSelect: (itemId: String, status: StockStatus) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = itemListContentPadding(),
    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
  ) {
    itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
      ItemRow(
        item = item,
        // 行の位置に応じて角の丸みを変え、一覧全体をひとまとまりに見せる
        shapes = ListItemDefaults.segmentedShapes(index = index, count = items.size),
        onStockStatusSelect = { status -> onStockStatusSelect(item.id, status) },
      )
    }
  }
}

/** 一覧は画面の端まで描きつつ、先頭と末尾の行がシステムバーやツールバーに隠れないようにする余白。 */
@Composable
private fun itemListContentPadding(): PaddingValues {
  val safeDrawingPadding = WindowInsets.safeDrawing.asPaddingValues()
  val layoutDirection = LocalLayoutDirection.current
  val spaceAboveToolbar = FloatingToolbarDefaults.ScreenOffset // 末尾の行との間
  val spaceBelowToolbar = FloatingToolbarDefaults.ScreenOffset // ItemsScreen がツールバーを浮かせる高さ
  val toolbarSpace = spaceAboveToolbar + FloatingToolbarDefaults.ContainerSize + spaceBelowToolbar
  return PaddingValues(
    start = safeDrawingPadding.calculateStartPadding(layoutDirection) + ListPadding,
    top = safeDrawingPadding.calculateTopPadding() + ListPadding,
    end = safeDrawingPadding.calculateEndPadding(layoutDirection) + ListPadding,
    bottom = safeDrawingPadding.calculateBottomPadding() + toolbarSpace,
  )
}

@Composable
private fun ItemRow(
  item: Item,
  shapes: ListItemShapes,
  onStockStatusSelect: (StockStatus) -> Unit,
) {
  SegmentedListItem(
    shapes = shapes,
    supportingContent = { Text(item.purchasePlace) },
    trailingContent = {
      StockStatusSelector(
        itemName = item.name,
        selectedStatus = item.stockStatus,
        onStatusSelect = onStockStatusSelect,
      )
    },
    verticalAlignment = Alignment.CenterVertically,
    // 背景の surfaceContainer に対して、ダークテーマでも行が明るく浮くようにする
    colors = ListItemDefaults.segmentedColors(
      containerColor = MaterialTheme.colorScheme.surfaceBright,
    ),
  ) {
    Text(item.name)
  }
}
