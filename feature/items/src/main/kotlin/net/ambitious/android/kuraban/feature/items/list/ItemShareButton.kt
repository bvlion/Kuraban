package net.ambitious.android.kuraban.feature.items.list

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import net.ambitious.android.kuraban.feature.items.R

/**
 * 商品を買い物リストのアプリへ共有するボタン。
 *
 * @param itemName 読み上げで、どの商品のボタンかを伝えるのに使う。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ItemShareButton(
  itemName: String,
  onClick: () -> Unit,
) {
  IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
    Icon(
      painter = painterResource(R.drawable.ic_share),
      contentDescription = stringResource(R.string.items_share_item, itemName),
    )
  }
}
