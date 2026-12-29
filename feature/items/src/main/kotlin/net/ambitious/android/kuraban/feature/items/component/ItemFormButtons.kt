package net.ambitious.android.kuraban.feature.items.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.ambitious.android.kuraban.feature.items.R

/**
 * 商品の入力を確定するボタンと、取りやめるボタン。
 *
 * @param submitLabel 確定するボタンの文字。
 * @param canSubmit 確定するボタンを押せるか。
 */
@Composable
internal fun ItemFormButtons(
  submitLabel: String,
  canSubmit: Boolean,
  onSubmitClick: () -> Unit,
  onCancelClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
  ) {
    TextButton(onClick = onCancelClick, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(R.string.item_form_cancel))
    }
    Button(onClick = onSubmitClick, shapes = ButtonDefaults.shapes(), enabled = canSubmit) {
      Text(submitLabel)
    }
  }
}
