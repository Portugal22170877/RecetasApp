package com.ivan.recetasapp.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ivan.recetasapp.screens.AddEditScreen
import com.ivan.recetasapp.screens.HomeScreen
import com.ivan.recetasapp.viewmodel.RecetaViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Add : Screen("add")
    object Edit : Screen("edit/{recetaId}") {
        fun createRoute(recetaId: Int) = "edit/$recetaId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    nombreUsuario: String,
    onCerrarSesion: () -> Unit,
    viewModel: RecetaViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                nombreUsuario = nombreUsuario,
                onNavigateToAdd = {
                    navController.navigate(Screen.Add.route)
                },
                onNavigateToEdit = { recetaId ->
                    navController.navigate(Screen.Edit.createRoute(recetaId))
                },
                onCerrarSesion = onCerrarSesion
            )
        }

        composable(Screen.Add.route) {
            AddEditScreen(
                viewModel = viewModel,
                recetaId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Edit.route,
            arguments = listOf(
                navArgument("recetaId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val recetaId = backStackEntry.arguments?.getInt("recetaId")
            AddEditScreen(
                viewModel = viewModel,
                recetaId = recetaId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}