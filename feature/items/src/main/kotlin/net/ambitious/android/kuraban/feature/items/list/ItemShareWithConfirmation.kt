package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LocalLifecycleOwner
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.feature.items.R
import net.ambitious.android.kuraban.feature.items.component.isResumed

/**
 * 共有ボタンの押下を受け付ける。共有していない商品はすぐに [onShare] を呼び、
 * 共有済みの商品は、もう一度共有するか確認してから呼ぶ。買い物リストにうっかり重ねて入れないようにするため。
 * この確認からは、共有せずに [onClearShareCheck] でチェックを外すこともできる。
 *
 * @param items 画面に並べている商品。
 * @param content 共有ボタンのある一覧。ボタンの押下は、引数の関数に渡す。
 */
@Composable
internal fun ItemShareWithConfirmation(
  items: List<Item>,
  onShare: (item: Item) -> Unit,
  onClearShareCheck: (item: Item) -> Unit,
  content: @Composable (onShareClick: (item: Item) -> Unit) -> Unit,
) {
  // 確認している商品。行の中に持つと、行が画面の外に出たときに確認が消える
  var itemIdToShareAgain by rememberSaveable { mutableStateOf<String?>(null) }
  val lifecycleOwner = LocalLifecycleOwner.current

  content { item ->
    // 共有シートが出るまでの間も押せる。裏に確認が出ないように、表示中だけ受け付ける
    if (lifecycleOwner.isResumed()) {
      when (item.shareStatus) {
        ShareStatus.NOT_SHARED -> {
          // プロセスの再生成で残った id があると、共有した直後に確認が出るので消す
          itemIdToShareAgain = null
          onShare(item)
        }
        ShareStatus.SHARED -> itemIdToShareAgain = item.id
      }
    }
  }

  // プロセスの再生成では id だけが残ることがあるので、共有済みの商品に限って確認を出す
  val itemToShareAgain = items.find {
    it.id == itemIdToShareAgain && it.shareStatus == ShareStatus.SHARED
  }
  if (itemToShareAgain != null) {
    ItemShareAgainConfirmationDialog(
      itemName = itemToShareAgain.name,
      onConfirmClick = {
        itemIdToShareAgain = null
        onShare(itemToShareAgain)
      },
      onClearCheckClick = {
        itemIdToShareAgain = null
        onClearShareCheck(itemToShareAgain)
      },
      onDismiss = { itemIdToShareAgain = null },
    )
  }
}

@Composable
private fun ItemShareAgainConfirmationDialog(
  itemName: String,
  onConfirmClick: () -> Unit,
  onClearCheckClick: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.item_share_again_dialog_title)) },
    text = { Text(stringResource(R.string.item_share_again_dialog_message, itemName)) },
    // 3つは横に並びきらず、ダイアログの折り返しに任せると順番が崩れるので、縦に並べる。
    // 上から、ダイアログが縦に積むときと同じく、確定のボタンを先頭にする
    confirmButton = {
      Column(horizontalAlignment = Alignment.End) {
        TextButton(onClick = onConfirmClick, shapes = ButtonDefaults.shapes()) {
          Text(stringResource(R.string.item_share_again_dialog_confirm))
        }
        TextButton(onClick = onClearCheckClick, shapes = ButtonDefaults.shapes()) {
          Text(stringResource(R.string.item_share_again_dialog_clear_check))
        }
        TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
          Text(stringResource(R.string.item_form_cancel))
        }
      }
    },
  )
}
