package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.list.ItemsRoute

/** 商品一覧の画面の行き先。 */
@Serializable
data object ItemsDestination

/**
 * NavHost に商品一覧の画面を登録する。
 *
 * @param onAddItemClick 商品を登録する操作が選ばれたときに呼ぶ。
 * @param onItemClick 一覧の商品が押されたときに、その商品の id を渡して呼ぶ。
 */
fun NavGraphBuilder.itemsScreen(
  onAddItemClick: () -> Unit,
  onItemClick: (itemId: String) -> Unit,
) {
  composable<ItemsDestination> {
    ItemsRoute(onAddItemClick = onAddItemClick, onItemClick = onItemClick)
  }
}
