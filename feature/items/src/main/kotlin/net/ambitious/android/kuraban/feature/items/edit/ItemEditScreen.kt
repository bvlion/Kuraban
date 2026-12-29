package net.ambitious.android.kuraban.feature.items.edit

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.model.isValidItemName
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme
import net.ambitious.android.kuraban.feature.items.R
import net.ambitious.android.kuraban.feature.items.component.ItemFormButtons
import net.ambitious.android.kuraban.feature.items.component.ItemFormLayout
import net.ambitious.android.kuraban.feature.items.component.ItemTextFields

@Composable
internal fun ItemEditRoute(
  itemId: String,
  onClose: () -> Unit,
  viewModel: ItemEditViewModel = hiltViewModel<ItemEditViewModel, ItemEditViewModel.Factory>(
    creationCallback = { factory -> factory.create(itemId) },
  ),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val shouldClose = when (val state = uiState) {
    ItemEditUiState.Loading -> false
    // 保存が終わってから閉じる。先に閉じると ViewModel が破棄され、保存が中断されることがある
    is ItemEditUiState.Loaded -> state.saveStatus == SaveStatus.SAVED
    ItemEditUiState.ItemNotFound -> true
  }
  LaunchedEffect(shouldClose) {
    if (shouldClose) onClose()
  }
  val lifecycleOwner = LocalLifecycleOwner.current
  ItemEditScreen(
    uiState = uiState,
    onSave = { name, purchasePlace ->
      // 閉じ始めても遷移が終わるまではボタンを押せる。
      // キャンセルや戻るの後に保存されないように、表示中だけ受け付ける
      if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        viewModel.updateItem(name, purchasePlace)
      }
    },
    onCancelClick = onClose,
  )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ItemEditScreen(
  uiState: ItemEditUiState,
  onSave: (name: String, purchasePlace: String) -> Unit,
  onCancelClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ItemFormLayout(modifier = modifier) {
    when (uiState) {
      ItemEditUiState.Loading -> LoadingIndicator(
        modifier = Modifier.align(Alignment.CenterHorizontally),
      )
      is ItemEditUiState.Loaded -> ItemEditForm(
        uiState = uiState,
        onSave = onSave,
        onCancelClick = onCancelClick,
      )
      // すぐに閉じるので何も出さない
      ItemEditUiState.ItemNotFound -> Unit
    }
  }
}

@Composable
private fun ColumnScope.ItemEditForm(
  uiState: ItemEditUiState.Loaded,
  onSave: (name: String, purchasePlace: String) -> Unit,
  onCancelClick: () -> Unit,
) {
  // 入力中の値はこの画面の中だけで使うので、ViewModel には持たせない。
  // 画面の回転やプロセスの再生成の後は、編集前の値ではなく入力中の値に戻る
  val nameState = rememberTextFieldState(initialText = uiState.originalItem.name)
  val purchasePlaceState =
    rememberTextFieldState(initialText = uiState.originalItem.purchasePlace.orEmpty())

  val canSave =
    uiState.saveStatus == SaveStatus.NOT_SAVED && isValidItemName(nameState.text.toString())
  val submit = {
    if (canSave) {
      onSave(nameState.text.toString(), purchasePlaceState.text.toString())
    }
  }

  ItemTextFields(
    nameState = nameState,
    purchasePlaceState = purchasePlaceState,
    onInputDone = submit,
  )
  ItemFormButtons(
    submitLabel = stringResource(R.string.item_edit_save),
    canSubmit = canSave,
    onSubmitClick = submit,
    onCancelClick = onCancelClick,
  )
}

@Preview
@Composable
private fun ItemEditScreenPreview() {
  KurabanTheme {
    ItemEditScreen(
      uiState = ItemEditUiState.Loaded(
        originalItem = Item(
          id = "1",
          name = "牛乳",
          purchasePlace = "スーパー",
          stockStatus = StockStatus.IN_STOCK,
        ),
        saveStatus = SaveStatus.NOT_SAVED,
      ),
      onSave = { _, _ -> },
      onCancelClick = {},
    )
  }
}
