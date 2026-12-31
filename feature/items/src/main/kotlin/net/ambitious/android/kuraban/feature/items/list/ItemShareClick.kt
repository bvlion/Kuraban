package net.ambitious.android.kuraban.feature.items.list

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.lifecycle.compose.LocalLifecycleOwner
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.model.ShareStatus
import net.ambitious.android.kuraban.feature.items.component.isResumed

/**
 * 共有ボタンを押したときに呼ぶ関数を返す。共有していない商品は [onShare] を呼ぶ。
 * 共有済みの商品は [onClearShareCheck] を呼び、共有はしない。
 */
@Composable
internal fun rememberOnShareClick(
  onShare: (item: Item) -> Unit,
  onClearShareCheck: (item: Item) -> Unit,
): (item: Item) -> Unit {
  val lifecycleOwner = LocalLifecycleOwner.current
  val doubleTapTimeoutMillis = LocalViewConfiguration.current.doubleTapTimeoutMillis
  // 商品の id ごとに、最後に押下を受け付けた時刻を持つ。ほかの商品の押下は待たせない
  val pressedAtMillisByItemId = remember { mutableMapOf<String, Long>() }
  return { item ->
    val nowMillis = SystemClock.uptimeMillis()
    val pressedAtMillis = pressedAtMillisByItemId[item.id] ?: 0L
    // 同じ商品を素早く2回押すと、付けたチェックがすぐ外れたり、外した直後に共有されたりする。
    // そうならないように、ダブルタップと見なす時間内の、同じ商品の次の押下は受け付けない。
    // 共有シートが出始めてからも押せることがあるので、表示中かも確かめる
    if (lifecycleOwner.isResumed() && nowMillis - pressedAtMillis > doubleTapTimeoutMillis) {
      pressedAtMillisByItemId[item.id] = nowMillis
      when (item.shareStatus) {
        ShareStatus.NOT_SHARED -> onShare(item)
        ShareStatus.SHARED -> onClearShareCheck(item)
      }
    }
  }
}
