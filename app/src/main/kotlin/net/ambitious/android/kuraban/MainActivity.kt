package net.ambitious.android.kuraban

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import net.ambitious.android.kuraban.core.ui.theme.KurabanTheme
import net.ambitious.android.kuraban.feature.account.anonymoussignin.AnonymousSignInRoute
import net.ambitious.android.kuraban.navigation.KurabanNavHost

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    setContent {
      KurabanTheme {
        KurabanNavHost()
        // どの画面を出していても匿名ログインを保つため、画面の外に置く
        AnonymousSignInRoute()
      }
    }
  }
}
