package net.ambitious.android.kuraban.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import net.ambitious.android.kuraban.R
import net.ambitious.android.kuraban.feature.account.accountbutton.AccountButtonRoute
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
  NavHost(
    navController = navController,
    startDestination = ItemsDestination,
  ) {
    itemsScreen(
      accountButton = { AccountButtonRoute(serverClientId = serverClientId) },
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
