package net.ambitious.android.kuraban.feature.items.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import net.ambitious.android.kuraban.feature.items.ItemsRoute

@Serializable
data object ItemsDestination

fun NavGraphBuilder.itemsScreen() {
    composable<ItemsDestination> { ItemsRoute() }
}
