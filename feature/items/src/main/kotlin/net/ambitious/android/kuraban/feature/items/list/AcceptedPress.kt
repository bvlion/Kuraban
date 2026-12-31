package net.ambitious.android.kuraban.feature.items.list

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.lifecycle.compose.LocalLifecycleOwner
import net.ambitious.android.kuraban.feature.items.component.isResumed

/**
 * 押下を受け付けるときだけ `onAccept` を呼ぶ関数を返す。次に当てはまる押下は受け付けない。
 * - 同じ `key` で直前に受け付けた押下から、ダブルタップと見なす時間内のもの。ほかの `key` の押下は待たせない
 * - 画面が表示中でない間のもの。別の画面が出始めてからも押せることがあるため
 */
@Composable
internal fun rememberRunIfPressAccepted(): (key: String, onAccept: () -> Unit) -> Unit {
  val lifecycleOwner = LocalLifecycleOwner.current
  val doubleTapTimeoutMillis = LocalViewConfiguration.current.doubleTapTimeoutMillis
  // key ごとの、最後に押下を受け付けた時刻
  val pressedAtMillisByKey = remember { mutableMapOf<String, Long>() }
  return { key, onAccept ->
    val nowMillis = SystemClock.uptimeMillis()
    val pressedAtMillis = pressedAtMillisByKey[key] ?: 0L
    if (lifecycleOwner.isResumed() && nowMillis - pressedAtMillis > doubleTapTimeoutMillis) {
      pressedAtMillisByKey[key] = nowMillis
      onAccept()
    }
  }
}
