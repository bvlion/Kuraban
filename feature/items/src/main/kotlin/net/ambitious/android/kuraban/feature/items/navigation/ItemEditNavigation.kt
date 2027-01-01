package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.edit.ItemEditRoute

@Serializable
data class ItemEditDestination(val itemId: String)

/** @param onClose 続けて呼ばれても、この画面より前は閉じないこと。 */
fun NavGraphBuilder.itemEditScreen(onClose: () -> Unit) {
  composable<ItemEditDestination> { backStackEntry ->
    ItemEditRoute(
      itemId = backStackEntry.toRoute<ItemEditDestination>().itemId,
      onClose = onClose,
    )
  }
}
