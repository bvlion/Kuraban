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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.core.domain.model.StockFilter
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme
import net.ambitious.android.kuraban.feature.items.R
import net.ambitious.android.kuraban.feature.items.component.isResumed

@Composable
internal fun ItemsRoute(
  onAddItemClick: () -> Unit,
  onItemClick: (itemId: String) -> Unit,
  viewModel: ItemsViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  ItemsScreen(
    uiState = uiState,
    onFilterSelect = viewModel::selectFilter,
    onStockStatusSelect = viewModel::setStockStatus,
    onItemClick = onItemClick,
    onShare = { item ->
      // 共有シートを開く時点でチェックを付ける。共有先まで選んだかは確かめない
      viewModel.setShareStatus(item.id, ShareStatus.SHARED)
      context.shareText(item.name)
    },
    onAddItemClick = onAddItemClick,
  )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ItemsScreen(
  uiState: ItemsUiState,
  onFilterSelect: (StockFilter) -> Unit,
  onStockStatusSelect: (itemId: String, status: StockStatus) -> Unit,
  onItemClick: (itemId: String) -> Unit,
  onShare: (item: Item) -> Unit,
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
        onFilterSelect = onFilterSelect,
        onStockStatusSelect = onStockStatusSelect,
        onItemClick = onItemClick,
        onShare = onShare,
        onAddItemClick = onAddItemClick,
      )
    }
  }
}

@Composable
private fun ItemsContent(
  uiState: ItemsUiState.Success,
  onFilterSelect: (StockFilter) -> Unit,
  onStockStatusSelect: (itemId: String, status: StockStatus) -> Unit,
  onItemClick: (itemId: String) -> Unit,
  onShare: (item: Item) -> Unit,
  onAddItemClick: () -> Unit,
) {
  // もう一度共有するか確認している商品。行の中に持つと、行が画面の外に出たときに確認が消える
  var itemIdToShareAgain by rememberSaveable { mutableStateOf<String?>(null) }
  val lifecycleOwner = LocalLifecycleOwner.current
  Box(modifier = Modifier.fillMaxSize()) {
    if (uiState.filteredItems.isEmpty()) {
      EmptyMessage(
        selectedFilter = uiState.selectedFilter,
        modifier = Modifier.align(Alignment.Center),
      )
    } else {
      // 絞り込みを切り替えたら一覧を作り直して先頭から表示する。
      // 作り直さないと直前に見ていた行の位置が保たれ、解除して増えた行が画面の上に隠れる
      key(uiState.selectedFilter) {
        ItemList(
          items = uiState.filteredItems,
          onStockStatusSelect = onStockStatusSelect,
          onItemClick = onItemClick,
          onShareClick = { item ->
            // 共有シートが出るまでの間も押せる。裏に確認が出ないように、表示中だけ受け付ける
            if (lifecycleOwner.isResumed()) {
              when (item.shareStatus) {
                ShareStatus.NOT_SHARED -> onShare(item)
                ShareStatus.SHARED -> itemIdToShareAgain = item.id
              }
            }
          },
        )
      }
    }

    StatusBarBackground(modifier = Modifier.align(Alignment.TopCenter))

    ItemsToolbar(
      selectedFilter = uiState.selectedFilter,
      onFilterSelect = onFilterSelect,
      onAddItemClick = onAddItemClick,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .windowInsetsPadding(
          WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        )
        .padding(bottom = FloatingToolbarDefaults.ScreenOffset),
    )
  }

  // プロセスの再生成では id だけが残ることがあるので、共有済みの商品に限って確認を出す
  val itemToShareAgain = uiState.filteredItems.find {
    it.id == itemIdToShareAgain && it.shareStatus == ShareStatus.SHARED
  }
  if (itemToShareAgain != null) {
    ItemShareAgainConfirmationDialog(
      itemName = itemToShareAgain.name,
      onConfirmClick = {
        itemIdToShareAgain = null
        onShare(itemToShareAgain)
      },
      onDismiss = { itemIdToShareAgain = null },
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

/** ヘッダがないので、ステータスバーの裏を通る一覧を半透明の背景で覆って時計などを読めるようにする。 */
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
      onFilterSelect = {},
      onStockStatusSelect = { _, _ -> },
      onItemClick = {},
      onShare = {},
      onAddItemClick = {},
    )
  }
}
