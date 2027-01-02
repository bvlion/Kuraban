package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockFilter
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme
import net.ambitious.android.kuraban.feature.items.R

@Composable
internal fun ItemsRoute(
  accountButton: @Composable () -> Unit,
  onAddItemClick: () -> Unit,
  onItemClick: (itemId: String) -> Unit,
  viewModel: ItemsViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  ItemsScreen(
    uiState = uiState,
    accountButton = accountButton,
    onFilterSelect = viewModel::selectFilter,
    onStockStatusSelect = viewModel::setStockStatus,
    onItemClick = onItemClick,
    onShare = { item ->
      // 共有先を選んだかは確かめず、開く時点でチェックを付ける
      viewModel.setShareStatus(item.id, ShareStatus.SHARED)
      context.shareText(item.name)
    },
    onClearShareCheck = { itemId -> viewModel.setShareStatus(itemId, ShareStatus.NOT_SHARED) },
    onAddItemClick = onAddItemClick,
  )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ItemsScreen(
  uiState: ItemsUiState,
  accountButton: @Composable () -> Unit,
  onFilterSelect: (StockFilter) -> Unit,
  onStockStatusSelect: (itemId: String, status: StockStatus) -> Unit,
  onItemClick: (itemId: String) -> Unit,
  onShare: (item: Item) -> Unit,
  onClearShareCheck: (itemId: String) -> Unit,
  onAddItemClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    when (uiState) {
      ItemsUiState.Loading -> Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        LoadingIndicator()
      }
      is ItemsUiState.Success -> ItemsContent(
        uiState = uiState,
        accountButton = accountButton,
        onFilterSelect = onFilterSelect,
        onStockStatusSelect = onStockStatusSelect,
        onItemClick = onItemClick,
        onShare = onShare,
        onClearShareCheck = onClearShareCheck,
        onAddItemClick = onAddItemClick,
      )
    }
  }
}

@Composable
private fun ItemsContent(
  uiState: ItemsUiState.Success,
  accountButton: @Composable () -> Unit,
  onFilterSelect: (StockFilter) -> Unit,
  onStockStatusSelect: (itemId: String, status: StockStatus) -> Unit,
  onItemClick: (itemId: String) -> Unit,
  onShare: (item: Item) -> Unit,
  onClearShareCheck: (itemId: String) -> Unit,
  onAddItemClick: () -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    if (uiState.filteredItems.isEmpty()) {
      EmptyMessage(
        selectedFilter = uiState.selectedFilter,
        modifier = Modifier.align(Alignment.Center),
      )
    } else {
      val onShareClick =
        rememberOnShareClick(onShare = onShare, onClearShareCheck = onClearShareCheck)
      // 作り直さないと行の位置が保たれ、絞り込みの解除で増えた行が画面の上に隠れる
      key(uiState.selectedFilter) {
        ItemList(
          items = uiState.filteredItems,
          onStockStatusSelect = onStockStatusSelect,
          onItemClick = onItemClick,
          onShareClick = onShareClick,
        )
      }
    }

    StatusBarBackground(modifier = Modifier.align(Alignment.TopCenter))

    ItemsToolbar(
      selectedFilter = uiState.selectedFilter,
      onFilterSelect = onFilterSelect,
      onAddItemClick = onAddItemClick,
      accountButton = accountButton,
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
private fun EmptyMessage(
  selectedFilter: StockFilter,
  modifier: Modifier = Modifier,
) {
  val messageRes = when (selectedFilter) {
    StockFilter.ALL -> R.string.items_empty_message_all
    StockFilter.OUT_OF_STOCK_ONLY -> R.string.items_empty_message_out_of_stock_only
  }
  Text(
    text = stringResource(messageRes),
    style = MaterialTheme.typography.titleMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = modifier,
  )
}

/** ヘッダがないので、裏を通る一覧で時計などが読みにくくならないように覆う。 */
@Composable
private fun StatusBarBackground(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .windowInsetsTopHeight(WindowInsets.statusBars)
      .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)),
  )
}

@Preview
@Composable
private fun ItemsScreenPreview() {
  KurabanTheme {
    ItemsScreen(
      uiState = ItemsUiState.Success(
        filteredItems = listOf(
          Item(
            id = "1",
            name = "牛乳",
            purchasePlace = "スーパー",
            stockStatus = StockStatus.IN_STOCK,
          ),
          Item(
            id = "2",
            name = "単3電池",
            purchasePlace = "ホームセンター",
            stockStatus = StockStatus.OUT_OF_STOCK,
            shareStatus = ShareStatus.SHARED,
          ),
        ),
        selectedFilter = StockFilter.ALL,
      ),
      accountButton = {},
      onFilterSelect = {},
      onStockStatusSelect = { _, _ -> },
      onItemClick = {},
      onShare = {},
      onClearShareCheck = {},
      onAddItemClick = {},
    )
  }
}
