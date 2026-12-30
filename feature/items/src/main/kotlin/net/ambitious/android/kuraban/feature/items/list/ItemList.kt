package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.feature.items.R
import net.ambitious.android.kuraban.feature.items.component.StockStatusSelector
import net.ambitious.android.kuraban.feature.items.component.itemRowColors

// 追加ボタン付きのツールバーの高さ。material3 の FAB の最大サイズに合わせた値で、公開の定数はない
private val TOOLBAR_WITH_FAB_HEIGHT = 80.dp

@Composable
internal fun ItemList(
  items: List<Item>,
  onStockStatusSelect: (itemId: String, status: StockStatus) -> Unit,
  onItemClick: (itemId: String) -> Unit,
  onShareClick: (item: Item) -> Unit,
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
        onRowClick = { onItemClick(item.id) },
        onShareClick = { onShareClick(item) },
      )
    }
  }
}

/** 一覧は画面の端まで描きつつ、先頭と末尾の行がシステムバーやツールバーに隠れないようにする余白。 */
@Composable
private fun itemListContentPadding(): PaddingValues {
  val safeDrawingPadding = WindowInsets.safeDrawing.asPaddingValues()
  val layoutDirection = LocalLayoutDirection.current
  // ツールバーの高さに、末尾の行との余白と、ツールバーを浮かせる余白を足す
  val toolbarSpace = TOOLBAR_WITH_FAB_HEIGHT + FloatingToolbarDefaults.ScreenOffset * 2
  return PaddingValues(
    start = safeDrawingPadding.calculateStartPadding(layoutDirection) + 16.dp,
    top = safeDrawingPadding.calculateTopPadding() + 16.dp,
    end = safeDrawingPadding.calculateEndPadding(layoutDirection) + 16.dp,
    bottom = safeDrawingPadding.calculateBottomPadding() + toolbarSpace,
  )
}

@Composable
private fun ItemRow(
  item: Item,
  shapes: ListItemShapes,
  onStockStatusSelect: (StockStatus) -> Unit,
  onRowClick: () -> Unit,
  onShareClick: () -> Unit,
) {
  val rowClickLabel = stringResource(R.string.items_edit_item)
  SegmentedListItem(
    onClick = onRowClick,
    shapes = shapes,
    // action を null にすると、行を押す操作はそのままで読み上げの説明だけが付く
    modifier = Modifier.semantics { onClick(label = rowClickLabel, action = null) },
    // 購入場所を決めていない商品は、空の行を残さず商品名だけにする
    supportingContent = item.purchasePlace?.let { purchasePlace -> { Text(purchasePlace) } },
    trailingContent = {
      Row(
        // ListItem は行末の部品の最小タッチ領域を小さくするので、間は自分で空ける。
        // 8dp は Android のアクセシビリティの指針にある、押せる部品どうしの間隔の目安
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // 買い物リストへ送るのは切らした商品なので、「なし」の行にだけ出す
        if (item.stockStatus == StockStatus.OUT_OF_STOCK) {
          ItemShareButton(
            itemName = item.name,
            shareStatus = item.shareStatus,
            onClick = onShareClick,
          )
        }
        StockStatusSelector(
          // 読み上げで行のボタンだけをたどっても、どの商品のものか分かるようにする
          contentDescriptionPrefix = item.name,
          selectedStatus = item.stockStatus,
          onStatusSelect = onStockStatusSelect,
        )
      }
    },
    verticalAlignment = Alignment.CenterVertically,
    colors = itemRowColors(),
  ) {
    Text(item.name)
  }
}
