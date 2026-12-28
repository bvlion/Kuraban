package net.ambitious.android.kuraban.feature.items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme

private val ScreenPadding = 16.dp

@Composable
internal fun ItemsRoute(viewModel: ItemsViewModel = hiltViewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  ItemsScreen(
    uiState = uiState,
    onOutOfStockOnlyChange = viewModel::setOutOfStockOnly,
    onStockChange = viewModel::setStock,
  )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ItemsScreen(
  uiState: ItemsUiState,
  onOutOfStockOnlyChange: (Boolean) -> Unit,
  onStockChange: (itemId: String, isInStock: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    when (uiState) {
      ItemsUiState.Loading -> Box(contentAlignment = Alignment.Center) {
        LoadingIndicator()
      }
      is ItemsUiState.Success -> ItemsContent(
        uiState = uiState,
        onOutOfStockOnlyChange = onOutOfStockOnlyChange,
        onStockChange = onStockChange,
      )
    }
  }
}

@Composable
private fun ItemsContent(
  uiState: ItemsUiState.Success,
  onOutOfStockOnlyChange: (Boolean) -> Unit,
  onStockChange: (itemId: String, isInStock: Boolean) -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    if (uiState.items.isEmpty()) {
      Text(
        text = stringResource(
          if (uiState.outOfStockOnly) R.string.items_empty_out_of_stock else R.string.items_empty,
        ),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.align(Alignment.Center),
      )
    } else {
      // 絞り込みを切り替えたら先頭から表示する。
      // 状態を引き継ぐと key で表示位置が保たれ、解除で増えた商品が画面の上に隠れる
      key(uiState.outOfStockOnly) {
        ItemList(items = uiState.items, onStockChange = onStockChange)
      }
    }

    // ヘッダがないため、ステータスバーの裏を通る一覧を背景色で覆って時計などを読めるようにする
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .windowInsetsTopHeight(WindowInsets.statusBars)
        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)),
    )

    FilterToolbar(
      outOfStockOnly = uiState.outOfStockOnly,
      onOutOfStockOnlyChange = onOutOfStockOnlyChange,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .windowInsetsPadding(
          WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        )
        .padding(bottom = FloatingToolbarDefaults.ScreenOffset),
    )
  }
}

@Composable
private fun ItemList(
  items: List<Item>,
  onStockChange: (itemId: String, isInStock: Boolean) -> Unit,
) {
  val insets = WindowInsets.safeDrawing.asPaddingValues()
  val layoutDirection = LocalLayoutDirection.current
  // 末尾の行が toolbar に隠れないだけの余白を確保する
  val toolbarSpace = FloatingToolbarDefaults.ContainerSize + FloatingToolbarDefaults.ScreenOffset * 2

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    state = rememberLazyListState(),
    contentPadding = PaddingValues(
      start = insets.calculateStartPadding(layoutDirection) + ScreenPadding,
      top = insets.calculateTopPadding() + ScreenPadding,
      end = insets.calculateEndPadding(layoutDirection) + ScreenPadding,
      bottom = insets.calculateBottomPadding() + toolbarSpace,
    ),
    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
  ) {
    itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
      SegmentedListItem(
        shapes = ListItemDefaults.segmentedShapes(index = index, count = items.size),
        supportingContent = { Text(item.purchasePlace) },
        trailingContent = {
          StockSelector(
            isInStock = item.isInStock,
            onStockChange = { isInStock -> onStockChange(item.id, isInStock) },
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
  }
}

@Composable
private fun StockSelector(
  isInStock: Boolean,
  onStockChange: (Boolean) -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  // 切らした商品が目に留まるように「なし」だけを目立つ色にする
  ConnectedChoice(
    firstLabel = stringResource(R.string.items_in_stock),
    secondLabel = stringResource(R.string.items_out_of_stock),
    firstSelected = isInStock,
    onSelect = onStockChange,
    firstColors = ToggleButtonDefaults.colors(
      checkedContainerColor = colorScheme.secondaryContainer,
      checkedContentColor = colorScheme.onSecondaryContainer,
    ),
    secondColors = ToggleButtonDefaults.colors(
      checkedContainerColor = colorScheme.errorContainer,
      checkedContentColor = colorScheme.onErrorContainer,
    ),
  )
}

@Composable
private fun FilterToolbar(
  outOfStockOnly: Boolean,
  onOutOfStockOnlyChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  HorizontalFloatingToolbar(
    expanded = true,
    modifier = modifier,
    colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
  ) {
    ConnectedChoice(
      firstLabel = stringResource(R.string.items_filter_all),
      secondLabel = stringResource(R.string.items_filter_out_of_stock),
      firstSelected = !outOfStockOnly,
      onSelect = { isFirst -> onOutOfStockOnlyChange(!isFirst) },
    )
  }
}

/**
 * どちらか一方を選ぶ connected button group。
 *
 * @param onSelect 1つ目を押すと true、2つ目を押すと false を渡す。
 */
@Composable
private fun ConnectedChoice(
  firstLabel: String,
  secondLabel: String,
  firstSelected: Boolean,
  onSelect: (isFirst: Boolean) -> Unit,
  firstColors: ToggleButtonColors = ToggleButtonDefaults.colors(),
  secondColors: ToggleButtonColors = ToggleButtonDefaults.colors(),
) {
  Row(
    modifier = Modifier.selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
  ) {
    ToggleButton(
      checked = firstSelected,
      onCheckedChange = { onSelect(true) },
      shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
      colors = firstColors,
      modifier = Modifier.semantics { role = Role.RadioButton },
    ) {
      Text(firstLabel)
    }
    ToggleButton(
      checked = !firstSelected,
      onCheckedChange = { onSelect(false) },
      shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
      colors = secondColors,
      modifier = Modifier.semantics { role = Role.RadioButton },
    ) {
      Text(secondLabel)
    }
  }
}

@Preview
@Composable
private fun ItemsScreenPreview() {
  KurabanTheme {
    ItemsScreen(
      uiState = ItemsUiState.Success(
        items = listOf(
          Item(id = "1", name = "牛乳", purchasePlace = "スーパー", isInStock = true),
          Item(id = "2", name = "単3電池", purchasePlace = "ホームセンター", isInStock = false),
        ),
        outOfStockOnly = false,
      ),
      onOutOfStockOnlyChange = {},
      onStockChange = { _, _ -> },
    )
  }
}
