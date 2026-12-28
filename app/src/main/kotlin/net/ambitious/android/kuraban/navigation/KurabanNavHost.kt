package net.ambitious.android.kuraban.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import net.ambitious.android.kuraban.feature.items.navigation.ItemsDestination
import net.ambitious.android.kuraban.feature.items.navigation.itemsScreen

@Composable
fun KurabanNavHost() {
    NavHost(
        navController = rememberNavController(),
        startDestination = ItemsDestination,
    ) {
        itemsScreen()
    }
}
