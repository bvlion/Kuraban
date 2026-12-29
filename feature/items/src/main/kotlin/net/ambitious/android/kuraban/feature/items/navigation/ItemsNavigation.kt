package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.ItemsRoute

/** 商品一覧の画面の行き先。 */
@Serializable
data object ItemsDestination

/** NavHost に商品一覧の画面を登録する。 */
fun NavGraphBuilder.itemsScreen() {
  composable<ItemsDestination> { ItemsRoute() }
}
