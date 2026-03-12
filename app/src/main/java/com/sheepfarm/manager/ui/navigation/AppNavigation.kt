package com.sheepfarm.manager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sheepfarm.manager.ui.screens.*
import com.sheepfarm.manager.ui.viewmodel.SheepViewModel

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object SheepList : Screen("sheepList")
    object SheepDetail : Screen("sheepDetail/{sheepId}") {
        fun createRoute(sheepId: Int) = "sheepDetail/$sheepId"
    }
    object AddSheep : Screen("addSheep")
    object RecordBirth : Screen("recordBirth")
    object WeightTracking : Screen("weightTracking")
    object Statistics : Screen("statistics")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: SheepViewModel
) {
    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.SheepList.route) {
            SheepListScreen(navController = navController, viewModel = viewModel)
        }
        composable(
            route = Screen.SheepDetail.route,
            arguments = listOf(navArgument("sheepId") { type = NavType.IntType })
        ) { backStackEntry ->
            val sheepId = backStackEntry.arguments?.getInt("sheepId") ?: return@composable
            SheepDetailScreen(navController = navController, viewModel = viewModel, sheepId = sheepId)
        }
        composable(Screen.AddSheep.route) {
            AddSheepScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.RecordBirth.route) {
            RecordBirthScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.WeightTracking.route) {
            WeightTrackingScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.Statistics.route) {
            StatisticsScreen(navController = navController, viewModel = viewModel)
        }
    }
}
