package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.feature.items.R

/**
 * 商品を買い物リストのアプリへ共有するボタン。
 * 共有済みの商品は、一覧を見てすぐ分かるように塗りつぶしのチェックにする。
 *
 * @param itemName 読み上げで、どの商品のボタンかを伝えるのに使う。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ItemShareButton(
  itemName: String,
  shareStatus: ShareStatus,
  onClick: () -> Unit,
) {
  when (shareStatus) {
    ShareStatus.NOT_SHARED -> IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
      Icon(
        painter = painterResource(R.drawable.ic_share),
        contentDescription = stringResource(R.string.items_share_item, itemName),
      )
    }
    ShareStatus.SHARED -> FilledIconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
      Icon(
        painter = painterResource(R.drawable.ic_check),
        contentDescription = stringResource(R.string.items_share_item_again, itemName),
      )
    }
  }
}
