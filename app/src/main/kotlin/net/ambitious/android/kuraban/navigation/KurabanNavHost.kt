package net.ambitious.android.kuraban.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import net.ambitious.android.kuraban.feature.items.navigation.ItemEditDestination
import net.ambitious.android.kuraban.feature.items.navigation.ItemRegistrationDestination
import net.ambitious.android.kuraban.feature.items.navigation.ItemsDestination
import net.ambitious.android.kuraban.feature.items.navigation.itemEditScreen
import net.ambitious.android.kuraban.feature.items.navigation.itemRegistrationScreen
import net.ambitious.android.kuraban.feature.items.navigation.itemsScreen

@Composable
fun KurabanNavHost() {
  val navController = rememberNavController()
  NavHost(
    navController = navController,
    startDestination = ItemsDestination,
  ) {
    itemsScreen(
      onAddItemClick = {
        // 連打しても登録画面が重ならないようにする
        navController.navigate(ItemRegistrationDestination) { launchSingleTop = true }
      },
      onItemClick = { itemId ->
        navController.navigate(ItemEditDestination(itemId)) { launchSingleTop = true }
      },
    )
    itemRegistrationScreen(
      // 閉じる画面を型で指定するので、続けて呼ばれても一覧までは閉じない
      onClose = { navController.popBackStack<ItemRegistrationDestination>(inclusive = true) },
    )
    itemEditScreen(
      onClose = { navController.popBackStack<ItemEditDestination>(inclusive = true) },
    )
  }
}
