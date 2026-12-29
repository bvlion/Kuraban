package net.ambitious.android.kuraban.feature.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.ambitious.android.kuraban.core.domain.model.StockStatus
import net.ambitious.android.kuraban.core.domain.model.isValidItemName
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme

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
    onRegisterClick = { name, purchasePlace, stockStatus ->
      // 閉じ始めても遷移が終わるまではボタンを押せる。
      // キャンセルや戻るの後に登録されないように、表示中だけ受け付ける
      if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        viewModel.register(name, purchasePlace, stockStatus)
      }
    },
    onCancelClick = onClose,
  )
}

@Composable
internal fun ItemRegistrationScreen(
  uiState: ItemRegistrationUiState,
  onRegisterClick: (name: String, purchasePlace: String, stockStatus: StockStatus) -> Unit,
  onCancelClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // 入力中の値はこの画面の中だけで使うので、ViewModel には持たせない。
  // どれも保存される状態なので、画面の回転やプロセスの再生成をまたいで残る
  val nameState = rememberTextFieldState()
  val purchasePlaceState = rememberTextFieldState()
  var selectedStockStatus by rememberSaveable { mutableStateOf(StockStatus.IN_STOCK) }

  val canRegister =
    uiState == ItemRegistrationUiState.Editing && isValidItemName(nameState.text.toString())
  val register = {
    if (canRegister) {
      onRegisterClick(
        nameState.text.toString(),
        purchasePlaceState.text.toString(),
        selectedStockStatus,
      )
    }
  }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        // ヘッダがないので、システムバーとキーボードを避ける余白をここで取る
        .windowInsetsPadding(WindowInsets.safeDrawing)
        // 横向きや大きい文字でもボタンまで届くようにする
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      ItemTextFields(
        nameState = nameState,
        purchasePlaceState = purchasePlaceState,
        onInputDone = register,
      )
      StockStatusField(
        selectedStatus = selectedStockStatus,
        onStatusSelect = { status -> selectedStockStatus = status },
      )
      RegistrationButtons(
        canRegister = canRegister,
        onRegisterClick = register,
        onCancelClick = onCancelClick,
      )
    }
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
        spokenSubject = label,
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

@Composable
private fun RegistrationButtons(
  canRegister: Boolean,
  onRegisterClick: () -> Unit,
  onCancelClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
  ) {
    TextButton(onClick = onCancelClick, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(R.string.item_registration_cancel))
    }
    Button(onClick = onRegisterClick, shapes = ButtonDefaults.shapes(), enabled = canRegister) {
      Text(stringResource(R.string.item_registration_register))
    }
  }
}

@Preview
@Composable
private fun ItemRegistrationScreenPreview() {
  KurabanTheme {
    ItemRegistrationScreen(
      uiState = ItemRegistrationUiState.Editing,
      onRegisterClick = { _, _, _ -> },
      onCancelClick = {},
    )
  }
}
