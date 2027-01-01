package net.ambitious.android.kuraban.feature.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
internal fun rememberLaunchIfIdle(): (block: suspend () -> Unit) -> Unit {
  val coroutineScope = rememberCoroutineScope()
  var launchedJob by remember { mutableStateOf<Job?>(null) }
  return { block ->
    if (launchedJob?.isActive != true) {
      launchedJob = coroutineScope.launch { block() }
    }
  }
}
