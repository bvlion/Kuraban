package net.ambitious.android.kuraban.feature.items.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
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
 * @param leadingButton 左端に置くボタン。指定しなければ何も置かない。
 */
@Composable
internal fun ItemFormButtons(
  submitLabel: String,
  canSubmit: Boolean,
  onSubmitClick: () -> Unit,
  onCancelClick: () -> Unit,
  leadingButton: (@Composable () -> Unit)? = null,
) {
  val arrangement = Arrangement.spacedBy(8.dp, Alignment.End)
  // 大きい文字で1行に収まらないときは、ボタンを縮めたり文字を折り返したりせず、次の行に送る
  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = arrangement,
  ) {
    if (leadingButton != null) {
      leadingButton()
      // 残りの幅を埋めて、左端のボタンとほかのボタンを両端に離す
      Spacer(Modifier.weight(1f))
    }
    // 次の行に送るときも、取りやめと確定のボタンは離さない
    FlowRow(horizontalArrangement = arrangement) {
      TextButton(onClick = onCancelClick, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.item_form_cancel))
      }
      Button(onClick = onSubmitClick, shapes = ButtonDefaults.shapes(), enabled = canSubmit) {
        Text(submitLabel)
      }
    }
  }
}
