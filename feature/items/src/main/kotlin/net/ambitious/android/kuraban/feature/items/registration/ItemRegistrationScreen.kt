package net.ambitious.android.kuraban.feature.items.registration

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.model.isValidItemName
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme
import net.ambitious.android.kuraban.feature.items.R
import net.ambitious.android.kuraban.feature.items.component.ItemFormButtons
import net.ambitious.android.kuraban.feature.items.component.ItemFormLayout
import net.ambitious.android.kuraban.feature.items.component.ItemTextFields
import net.ambitious.android.kuraban.feature.items.component.StockStatusSelector
import net.ambitious.android.kuraban.feature.items.component.itemRowColors

@Composable
internal fun ItemRegistrationRoute(
  onClose: () -> Unit,
  viewModel: ItemRegistrationViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  // 登録が終わってから閉じる。先に閉じると ViewModel が破棄され、登録が中断されることがある
  LaunchedEffect(uiState) {
    if (uiState == ItemRegistrationUiState.Registered) onClose()
  }
  val lifecycleOwner = LocalLifecycleOwner.current
  ItemRegistrationScreen(
    uiState = uiState,
    onRegister = { name, purchasePlace, stockStatus ->
      // 閉じ始めても遷移が終わるまではボタンを押せる。
      // キャンセルや戻るの後に登録されないように、表示中だけ受け付ける
      if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        viewModel.addItem(name, purchasePlace, stockStatus)
      }
    },
    onCancelClick = onClose,
  )
}

@Composable
internal fun ItemRegistrationScreen(
  uiState: ItemRegistrationUiState,
  onRegister: (name: String, purchasePlace: String, stockStatus: StockStatus) -> Unit,
  onCancelClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // 入力中の値はこの画面の中だけで使うので、ViewModel には持たせない。
  // 入力値と選択は、画面の回転やプロセスの再生成の後も残る
  val nameState = rememberTextFieldState()
  val purchasePlaceState = rememberTextFieldState()
  var selectedStockStatus by rememberSaveable { mutableStateOf(StockStatus.IN_STOCK) }

  val canRegister =
    uiState == ItemRegistrationUiState.Editing && isValidItemName(nameState.text.toString())
  val submit = {
    if (canRegister) {
      onRegister(
        nameState.text.toString(),
        purchasePlaceState.text.toString(),
        selectedStockStatus,
      )
    }
  }

  ItemFormLayout(modifier = modifier) {
    ItemTextFields(
      nameState = nameState,
      purchasePlaceState = purchasePlaceState,
      onInputDone = submit,
    )
    StockStatusField(
      selectedStatus = selectedStockStatus,
      onStatusSelect = { status -> selectedStockStatus = status },
    )
    ItemFormButtons(
      submitLabel = stringResource(R.string.item_registration_register),
      canSubmit = canRegister,
      onSubmitClick = submit,
      onCancelClick = onCancelClick,
    )
  }
}

@Composable
private fun StockStatusField(
  selectedStatus: StockStatus,
  onStatusSelect: (StockStatus) -> Unit,
) {
  val label = stringResource(R.string.item_registration_stock_status_label)
  SegmentedListItem(
    shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
    trailingContent = {
      StockStatusSelector(
        contentDescriptionPrefix = label,
        selectedStatus = selectedStatus,
        onStatusSelect = onStatusSelect,
      )
    },
    verticalAlignment = Alignment.CenterVertically,
    colors = itemRowColors(),
  ) {
    Text(label)
  }
}

@Preview
@Composable
private fun ItemRegistrationScreenPreview() {
  KurabanTheme {
    ItemRegistrationScreen(
      uiState = ItemRegistrationUiState.Editing,
      onRegister = { _, _, _ -> },
      onCancelClick = {},
    )
  }
}
