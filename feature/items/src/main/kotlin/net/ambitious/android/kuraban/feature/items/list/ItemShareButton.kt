package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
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
 * 共有済みの商品は、一覧を見てすぐ分かるように、薄くした共有のアイコンにチェックマークを重ねる。
 * 押すとチェックが外れる。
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
  IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
    when (shareStatus) {
      ShareStatus.NOT_SHARED -> Icon(
        painter = painterResource(R.drawable.ic_share),
        contentDescription = stringResource(R.string.items_share_item, itemName),
      )
      ShareStatus.SHARED -> CheckedShareIcon(
        contentDescription = stringResource(R.string.items_clear_share_check, itemName),
      )
    }
  }
}

/** 薄くした共有のアイコンに、チェックマークを大きく重ねた絵。 */
@Composable
private fun CheckedShareIcon(contentDescription: String) {
  Box(contentAlignment = Alignment.Center) {
    Icon(
      painter = painterResource(R.drawable.ic_share),
      contentDescription = contentDescription,
      // 薄くしても押せないボタンに見えないように、無効状態の 38% より濃い半分にする
      tint = LocalContentColor.current.copy(alpha = 0.5f),
    )
    Icon(
      painter = painterResource(R.drawable.ic_check),
      // 読み上げの文言は共有のアイコンの側に付けている
      contentDescription = null,
      // 下の共有のアイコン（24dp）より大きくする。40dp は実機で 32dp と見比べて決めた
      modifier = Modifier.size(40.dp),
      // 押せることが伝わるように、操作する部品に使う primary で描く
      tint = MaterialTheme.colorScheme.primary,
    )
  }
}
