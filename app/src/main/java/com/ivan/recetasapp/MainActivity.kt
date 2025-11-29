package com.ivan.recetasapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ivan.recetasapp.screens.AddEditScreen
import com.ivan.recetasapp.screens.HomeScreen
import com.ivan.recetasapp.screens.LoginScreen
import com.ivan.recetasapp.ui.theme.RecetasAppTheme
import com.ivan.recetasapp.viewmodel.RecetaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecetasAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: RecetaViewModel = viewModel()
                    var nombreUsuario by remember { mutableStateOf("") }
                    
                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = { usuario ->
                                    nombreUsuario = usuario
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }
                        
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                nombreUsuario = nombreUsuario,
                                onNavigateToAdd = {
                                    navController.navigate("add")
                                },
                                onNavigateToEdit = { recetaId ->
                                    navController.navigate("edit/$recetaId")
                                },
                                onCerrarSesion = {
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                        
                        composable("add") {
                            AddEditScreen(
                                viewModel = viewModel,
                                recetaId = null,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        
                        composable(
                            route = "edit/{recetaId}",
                            arguments = listOf(navArgument("recetaId") { type = NavType.IntType })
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
            }
        }
    }
}