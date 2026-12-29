package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.edit.ItemEditRoute

/** 商品を編集する画面の行き先。 */
@Serializable
data class ItemEditDestination(val itemId: String)

/**
 * NavHost に商品を編集する画面を登録する。
 *
 * @param onClose この画面を閉じるときに呼ぶ。続けて呼ばれても、この画面より前は閉じないこと。
 */
fun NavGraphBuilder.itemEditScreen(onClose: () -> Unit) {
  composable<ItemEditDestination> { backStackEntry ->
    ItemEditRoute(
      itemId = backStackEntry.toRoute<ItemEditDestination>().itemId,
      onClose = onClose,
    )
  }
}
