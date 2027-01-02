package net.ambitious.android.kuraban.feature.items.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.list.ItemsRoute

@Serializable
data object ItemsDestination

fun NavGraphBuilder.itemsScreen(
  accountButton: @Composable () -> Unit,
  onAddItemClick: () -> Unit,
  onItemClick: (itemId: String) -> Unit,
) {
  composable<ItemsDestination> {
    ItemsRoute(
      accountButton = accountButton,
      onAddItemClick = onAddItemClick,
      onItemClick = onItemClick,
    )
  }
}
