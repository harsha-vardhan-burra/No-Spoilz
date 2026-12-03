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

    /** Builds the concrete edit route for the given item id. */
    fun editWatchItem(itemId: Long): String = "edit_watch_item/$itemId"
}

/**
 * App-level navigation host containing the watchlist feature screens.
 *
 * Each destination scopes its own [WatchlistViewModel] via hiltViewModel()
 * (NavBackStackEntry-scoped). The events stream is therefore isolated per
 * screen, the list screen's tab/filter state survives on the back stack, and
 * this host stays decoupled from feature ViewModels. Cross-screen list
 * updates need no shared instance: the repository is a singleton and its
 * Room-backed getAll() Flow re-emits the current table state when the list
 * screen's collector resumes.
 */
@Composable
fun NoSpoilzNavHost(
    navController: NavHostController,
    startDestination: String = NavRoutes.WATCHLIST
) {
    NavHost(navController, startDestination) {
        composable(NavRoutes.WATCHLIST) {
            val viewModel: WatchlistViewModel = hiltViewModel()
            WatchlistScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(NavRoutes.ADD_WATCH_ITEM) },
                onEditClick = { item ->
                    navController.navigate(NavRoutes.editWatchItem(item.id))
                }
            )
        }

        composable(
            route = NavRoutes.EDIT_WATCH_ITEM,
            arguments = listOf(navArgument("itemId") { type = NavType.LongType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getLong("itemId")
            val viewModel: WatchlistViewModel = hiltViewModel()
            AddEditWatchItemScreen(
                itemId = itemId,
                viewModel = viewModel,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.ADD_WATCH_ITEM) {
            val viewModel: WatchlistViewModel = hiltViewModel()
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
    NoSpoilzNavHost(navController, startDestination)
}
