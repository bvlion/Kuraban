package net.ambitious.android.kuraban.feature.items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme

@Composable
internal fun ItemsRoute(viewModel: ItemsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ItemsScreen(
        uiState = uiState,
        onOutOfStockOnlyChange = viewModel::setOutOfStockOnly,
        onStockChange = viewModel::setStock,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ItemsScreen(
    uiState: ItemsUiState,
    onOutOfStockOnlyChange: (Boolean) -> Unit,
    onStockChange: (itemId: String, isInStock: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.items_title)) }) },
    ) { innerPadding ->
        when (uiState) {
            ItemsUiState.Loading -> CenteredBox(Modifier.padding(innerPadding)) {
                CircularProgressIndicator()
            }
            is ItemsUiState.Success -> ItemsContent(
                uiState = uiState,
                contentPadding = innerPadding,
                onOutOfStockOnlyChange = onOutOfStockOnlyChange,
                onStockChange = onStockChange,
            )
        }
    }
}

@Composable
private fun ItemsContent(
    uiState: ItemsUiState.Success,
    contentPadding: PaddingValues,
    onOutOfStockOnlyChange: (Boolean) -> Unit,
    onStockChange: (itemId: String, isInStock: Boolean) -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    // 下側の余白は一覧の contentPadding に渡し、ナビゲーションバーの裏までスクロールできるようにする
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = contentPadding.calculateStartPadding(layoutDirection),
                top = contentPadding.calculateTopPadding(),
                end = contentPadding.calculateEndPadding(layoutDirection),
            ),
    ) {
        FilterChip(
            selected = uiState.outOfStockOnly,
            onClick = { onOutOfStockOnlyChange(!uiState.outOfStockOnly) },
            label = { Text(stringResource(R.string.items_filter_out_of_stock)) },
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        if (uiState.items.isEmpty()) {
            CenteredBox {
                Text(
                    stringResource(
                        if (uiState.outOfStockOnly) {
                            R.string.items_empty_out_of_stock
                        } else {
                            R.string.items_empty
                        },
                    ),
                )
            }
        } else {
            // 絞り込みを切り替えたら先頭から表示する。
            // 状態を引き継ぐと key で表示位置が保たれ、解除で増えた商品が画面の上に隠れる
            key(uiState.outOfStockOnly) {
                LazyColumn(
                    state = rememberLazyListState(),
                    contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                ) {
                    items(uiState.items, key = Item::id) { item ->
                        ItemRow(
                            item = item,
                            onStockChange = { isInStock -> onStockChange(item.id, isInStock) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemRow(
    item: Item,
    onStockChange: (Boolean) -> Unit,
) {
    ListItem(
        supportingContent = { Text(item.purchasePlace) },
        trailingContent = {
            StockSelector(isInStock = item.isInStock, onStockChange = onStockChange)
        },
    ) {
        Text(item.name)
    }
}

@Composable
private fun StockSelector(
    isInStock: Boolean,
    onStockChange: (Boolean) -> Unit,
) {
    val options = listOf(true to R.string.items_in_stock, false to R.string.items_out_of_stock)
    SingleChoiceSegmentedButtonRow {
        options.forEachIndexed { index, (value, labelRes) ->
            SegmentedButton(
                selected = isInStock == value,
                onClick = { onStockChange(value) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            ) {
                Text(stringResource(labelRes))
            }
        }
    }
}

@Composable
private fun CenteredBox(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        content()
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
