package net.ambitious.android.kuraban.feature.items.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import net.ambitious.android.kuraban.feature.items.R

@Composable
internal fun ItemTextFields(
  nameState: TextFieldState,
  purchasePlaceState: TextFieldState,
  onInputDone: () -> Unit,
) {
  val nameFocusRequester = remember { FocusRequester() }
  var hasRequestedInitialFocus by rememberSaveable { mutableStateOf(false) }
  // 最初の1回だけ。作り直すたびに呼ぶと、回転で購入場所の入力中でも商品名の欄に移る
  LaunchedEffect(Unit) {
    if (!hasRequestedInitialFocus) {
      nameFocusRequester.requestFocus()
      hasRequestedInitialFocus = true
    }
  }

  OutlinedTextField(
    state = nameState,
    modifier = Modifier
      .fillMaxWidth()
      .focusRequester(nameFocusRequester),
    label = { Text(stringResource(R.string.item_name_label)) },
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
    lineLimits = TextFieldLineLimits.SingleLine,
  )
  OutlinedTextField(
    state = purchasePlaceState,
    modifier = Modifier.fillMaxWidth(),
    label = { Text(stringResource(R.string.item_purchase_place_label)) },
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    // 指定すると既定の動作（キーボードを閉じる）が呼ばれなくなるので、ここで呼ぶ
    onKeyboardAction = { performDefaultAction ->
      performDefaultAction()
      onInputDone()
    },
    lineLimits = TextFieldLineLimits.SingleLine,
  )
}
