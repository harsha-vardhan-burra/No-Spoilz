package com.nospoilz.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nospoilz.watchlist.AddEditWatchItemScreen
import com.nospoilz.watchlist.WatchlistScreen
import com.nospoilz.watchlist.WatchlistViewModel

/**
 * Navigation route constants.
 */
object NavRoutes {
    const val WATCHLIST = "watchlist"
    const val ADD_WATCH_ITEM = "add_watch_item"
    const val EDIT_WATCH_ITEM = "edit_watch_item/{itemId}"
}

/**
 * App-level navigation host containing the watchlist feature screens.
 *
 * WatchlistViewModel is hoisted to the NavHost level so a single instance
 * is shared across all destinations. This preserves reactive state and
 * prevents write abortion when popping back.
 */
@Composable
fun NoSpoilzNavHost(
    navController: NavHostController,
    startDestination: String = NavRoutes.WATCHLIST,
    viewModel: WatchlistViewModel = hiltViewModel()
) {
    NavHost(navController, startDestination) {
        composable(NavRoutes.WATCHLIST) {
            WatchlistScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(NavRoutes.ADD_WATCH_ITEM) },
                onEditClick = { item ->
                    navController.navigate("${NavRoutes.EDIT_WATCH_ITEM.replace("{itemId}", "")}${item.id}")
                }
            )
        }

        composable(
            route = NavRoutes.EDIT_WATCH_ITEM,
            arguments = listOf(navArgument("itemId") { type = NavType.LongType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getLong("itemId")
            AddEditWatchItemScreen(
                itemId = itemId,
                viewModel = viewModel,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.ADD_WATCH_ITEM) {
            AddEditWatchItemScreen(
                itemId = null,
                viewModel = viewModel,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}

/**
 * Convenience composable that remembers its own NavController.
 */
@Composable
fun NoSpoilzAppNavHost(startDestination: String = NavRoutes.WATCHLIST) {
    val navController = rememberNavController()
    val viewModel: WatchlistViewModel = hiltViewModel()
    NoSpoilzNavHost(navController, startDestination, viewModel)
}