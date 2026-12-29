package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.registration.ItemRegistrationRoute

/** 商品を登録する画面の行き先。 */
@Serializable
data object ItemRegistrationDestination

/**
 * NavHost に商品を登録する画面を登録する。
 *
 * @param onClose この画面を閉じるときに呼ぶ。続けて呼ばれても、この画面より前は閉じないこと。
 */
fun NavGraphBuilder.itemRegistrationScreen(onClose: () -> Unit) {
  composable<ItemRegistrationDestination> { ItemRegistrationRoute(onClose = onClose) }
}
