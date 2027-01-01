package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.list.ItemsRoute

@Serializable
data object ItemsDestination

fun NavGraphBuilder.itemsScreen(
  onAddItemClick: () -> Unit,
  onItemClick: (itemId: String) -> Unit,
) {
  composable<ItemsDestination> {
    ItemsRoute(onAddItemClick = onAddItemClick, onItemClick = onItemClick)
  }
}
