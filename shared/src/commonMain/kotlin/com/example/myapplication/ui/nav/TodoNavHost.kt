package com.example.myapplication.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.detail.TaskDetailScreen
import com.example.myapplication.ui.list.TaskListScreen

@Composable
fun TodoNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = TodoDestinations.LIST_ROUTE,
    ) {
        composable(TodoDestinations.LIST_ROUTE) {
            TaskListScreen(
                onAddTask = { navController.navigate(TodoDestinations.newTask()) },
                onTaskClick = { id -> navController.navigate(TodoDestinations.detail(id)) },
            )
        }

        composable(
            route = TodoDestinations.DETAIL_ROUTE_WITH_ARG,
            arguments = listOf(
                navArgument(TodoDestinations.TASK_ID_ARG) { type = NavType.LongType }
            ),
        ) {
            TaskDetailScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
