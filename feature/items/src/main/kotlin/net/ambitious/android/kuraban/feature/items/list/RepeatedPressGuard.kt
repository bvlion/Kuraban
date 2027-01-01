package net.ambitious.android.kuraban.feature.items.list

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.lifecycle.compose.LocalLifecycleOwner
import net.ambitious.android.kuraban.feature.items.component.isResumed

@Composable
internal fun rememberRepeatedPressGuard(): (key: String, onAccept: () -> Unit) -> Unit {
  val lifecycleOwner = LocalLifecycleOwner.current
  val doubleTapTimeoutMillis = LocalViewConfiguration.current.doubleTapTimeoutMillis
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
