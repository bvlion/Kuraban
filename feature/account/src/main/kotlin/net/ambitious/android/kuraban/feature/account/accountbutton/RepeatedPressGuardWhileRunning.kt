package net.ambitious.android.kuraban.feature.account.accountbutton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import net.ambitious.android.kuraban.core.ui.isResumed

// いつ終わるか分からない処理の間の押下は、時間で区切る連打対策では防げないので、終わりで区切る
@Composable
internal fun rememberRepeatedPressGuardWhileRunning(): (onAccept: suspend () -> Unit) -> Unit {
  val lifecycleOwner = LocalLifecycleOwner.current
  val coroutineScope = rememberCoroutineScope()
  var acceptedJob by remember { mutableStateOf<Job?>(null) }
  return { onAccept ->
    if (lifecycleOwner.isResumed() && acceptedJob?.isActive != true) {
      acceptedJob = coroutineScope.launch { onAccept() }
    }
  }
}
