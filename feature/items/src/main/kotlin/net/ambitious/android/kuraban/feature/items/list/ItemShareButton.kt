package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.feature.items.R

/**
 * 商品を買い物リストのアプリへ共有するボタン。
 * 共有済みの商品は、一覧を見てすぐ分かるようにチェックのバッジを重ねる。
 * もう一度共有できるので、ボタンは共有のアイコンのまま残す。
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
  val contentDescription = stringResource(
    when (shareStatus) {
      ShareStatus.NOT_SHARED -> R.string.items_share_item
      ShareStatus.SHARED -> R.string.items_share_item_again
    },
    itemName,
  )
  Box {
    IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
      Icon(
        painter = painterResource(R.drawable.ic_share),
        contentDescription = contentDescription,
      )
    }
    // ボタンは中身を丸く切り抜くので、バッジはボタンの外側に重ねる
    if (shareStatus == ShareStatus.SHARED) {
      SharedBadge(modifier = Modifier.align(Alignment.TopEnd))
    }
  }
}

@Composable
private fun SharedBadge(modifier: Modifier = Modifier) {
  Badge(
    // 一覧を見てすぐ分かるように、標準の大きいバッジ（16dp）より大きくする
    modifier = modifier.size(20.dp),
    containerColor = MaterialTheme.colorScheme.primary,
  ) {
    Icon(
      painter = painterResource(R.drawable.ic_check),
      // 共有済みであることはボタンの読み上げで伝える
      contentDescription = null,
      modifier = Modifier.size(12.dp),
    )
  }
}
