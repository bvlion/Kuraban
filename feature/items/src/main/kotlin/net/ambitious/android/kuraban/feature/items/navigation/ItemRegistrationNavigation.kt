package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.registration.ItemRegistrationRoute

@Serializable
data object ItemRegistrationDestination

/** @param onClose 続けて呼ばれても、この画面より前は閉じないこと。 */
fun NavGraphBuilder.itemRegistrationScreen(onClose: () -> Unit) {
  composable<ItemRegistrationDestination> { ItemRegistrationRoute(onClose = onClose) }
}
