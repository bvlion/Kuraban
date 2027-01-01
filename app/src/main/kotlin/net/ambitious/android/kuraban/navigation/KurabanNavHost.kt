package net.ambitious.android.kuraban.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import net.ambitious.android.kuraban.R
import net.ambitious.android.kuraban.feature.account.AccountButtonRoute
import net.ambitious.android.kuraban.feature.account.AccountViewModel
import net.ambitious.android.kuraban.feature.items.navigation.ItemEditDestination
import net.ambitious.android.kuraban.feature.items.navigation.ItemRegistrationDestination
import net.ambitious.android.kuraban.feature.items.navigation.ItemsDestination
import net.ambitious.android.kuraban.feature.items.navigation.itemEditScreen
import net.ambitious.android.kuraban.feature.items.navigation.itemRegistrationScreen
import net.ambitious.android.kuraban.feature.items.navigation.itemsScreen

@Composable
fun KurabanNavHost() {
  val navController = rememberNavController()
  // google-services.json から作られるリソース
  val serverClientId = stringResource(R.string.default_web_client_id)
  // 一覧の読み込みを待たずに匿名ログインを始めるため、画面の外で作る
  val accountViewModel: AccountViewModel = hiltViewModel()
  NavHost(
    navController = navController,
    startDestination = ItemsDestination,
  ) {
    itemsScreen(
      accountButton = {
        AccountButtonRoute(serverClientId = serverClientId, viewModel = accountViewModel)
      },
      onAddItemClick = {
        navController.navigate(ItemRegistrationDestination) { launchSingleTop = true }
      },
      onItemClick = { itemId ->
        navController.navigate(ItemEditDestination(itemId)) { launchSingleTop = true }
      },
    )
    itemRegistrationScreen(
      onClose = { navController.popBackStack<ItemRegistrationDestination>(inclusive = true) },
    )
    itemEditScreen(
      onClose = { navController.popBackStack<ItemEditDestination>(inclusive = true) },
    )
  }
}
