package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.feature.items.R

/** 共有済みの商品をもう一度共有するか確認する。買い物リストにうっかり重ねて入れないようにする。 */
@Composable
internal fun ItemShareAgainConfirmationDialog(
  itemName: String,
  onConfirmClick: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.item_share_again_dialog_title)) },
    text = { Text(stringResource(R.string.item_share_again_dialog_message, itemName)) },
    confirmButton = {
      TextButton(onClick = onConfirmClick, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.item_share_again_dialog_confirm))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.item_form_cancel))
      }
    },
  )
}
