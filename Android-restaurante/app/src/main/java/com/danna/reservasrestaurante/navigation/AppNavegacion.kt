package com.danna.reservasrestaurante.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.danna.reservasrestaurante.pantallas.AltaReservaScreen
import com.danna.reservasrestaurante.pantallas.EditarReservaScreen
import com.danna.reservasrestaurante.pantallas.ListaReservasScreen
import com.danna.reservasrestaurante.viewmodel.ReservaViewModel

@Composable
fun AppNavegacion() {
    val navController = rememberNavController()
    val viewModel: ReservaViewModel = viewModel()

    NavHost(navController = navController, startDestination = "lista") {

        composable("lista") {
            ListaReservasScreen(
                viewModel = viewModel,
                alAgregar = { navController.navigate("alta") },
                alEditar = { id -> navController.navigate("editar/$id") }
            )
        }

        composable("alta") {
            AltaReservaScreen(
                viewModel = viewModel,
                alTerminar = { navController.popBackStack() }
            )
        }

        composable(
            route = "editar/{reservaId}",
            arguments = listOf(navArgument("reservaId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("reservaId") ?: 0
            EditarReservaScreen(
                reservaId = id,
                viewModel = viewModel,
                alTerminar = { navController.popBackStack() }
            )
        }
    }
}
