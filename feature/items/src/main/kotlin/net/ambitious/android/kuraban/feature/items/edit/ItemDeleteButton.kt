package net.ambitious.android.kuraban.feature.items.edit

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.feature.items.R

/**
 * 商品を削除するボタン。削除は元に戻せないので、押されたら確認してから [onDelete] を呼ぶ。
 *
 * @param itemName 確認の文に出す商品名。
 */
@Composable
internal fun ItemDeleteButton(
  itemName: String,
  enabled: Boolean,
  onDelete: () -> Unit,
) {
  // 画面の回転などで確認が消えないようにする
  var isConfirming by rememberSaveable { mutableStateOf(false) }

  DestructiveTextButton(
    label = stringResource(R.string.item_edit_delete),
    enabled = enabled,
    onClick = { isConfirming = true },
  )
  if (isConfirming) {
    ItemDeleteConfirmationDialog(
      itemName = itemName,
      onConfirmClick = {
        isConfirming = false
        onDelete()
      },
      onDismiss = { isConfirming = false },
    )
  }
}

@Composable
private fun ItemDeleteConfirmationDialog(
  itemName: String,
  onConfirmClick: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.item_delete_dialog_title)) },
    text = { Text(stringResource(R.string.item_delete_dialog_message, itemName)) },
    confirmButton = {
      DestructiveTextButton(
        label = stringResource(R.string.item_edit_delete),
        onClick = onConfirmClick,
      )
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.item_form_cancel))
      }
    },
  )
}

/** 削除のような取り消せない操作のボタン。ほかのボタンと見分けられる色にする。 */
@Composable
private fun DestructiveTextButton(
  label: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
) {
  TextButton(
    onClick = onClick,
    shapes = ButtonDefaults.shapes(),
    enabled = enabled,
    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
  ) {
    Text(label)
  }
}
