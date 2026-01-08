package com.example.myplantarium

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myplantarium.model.Tanaman
import com.example.myplantarium.ui.screens.AddPlantScreen
import com.example.myplantarium.ui.screens.DetailScreen
import com.example.myplantarium.ui.screens.LoginScreen
import com.example.myplantarium.ui.screens.PlantListScreen
import com.google.gson.Gson

object Routes {
    const val LOGIN = "login"
    const val ADD_PLANT = "add_plant"

    const val PLANT_LIST = "plant_list/{isAdmin}"
    fun plantList(isAdmin: Boolean) = "plant_list/$isAdmin"

    // REQ-11, 12, 13: Tambahkan isAdmin ke rute detail
    const val PLANT_DETAIL = "plant_detail/{isAdmin}/{tanamanJson}"
    fun plantDetail(isAdmin: Boolean, tanamanJson: String) = "plant_detail/$isAdmin/$tanamanJson"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val gson = Gson()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = {
                role ->
                val isAdmin = role == "admin"
                navController.navigate(Routes.plantList(isAdmin)) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }

        composable(
            route = Routes.PLANT_LIST,
            arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })
        ) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            PlantListScreen(
                isAdmin = isAdmin,
                onNavigateToDetail = {
                    tanaman ->
                    val tanamanJson = gson.toJson(tanaman)
                    // Teruskan status admin saat navigasi ke detail
                    navController.navigate(Routes.plantDetail(isAdmin, tanamanJson))
                }
            )
        }

        composable(
            route = Routes.PLANT_DETAIL,
            arguments = listOf(
                navArgument("isAdmin") { type = NavType.BoolType },
                navArgument("tanamanJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            val tanamanJson = backStackEntry.arguments?.getString("tanamanJson")
            val tanaman = gson.fromJson(tanamanJson, Tanaman::class.java)
            DetailScreen(
                tanaman = tanaman, 
                isAdmin = isAdmin,
                onBeliClick = { /* TODO */ },
                onDeleteSuccess = { navController.popBackStack() } // Kembali setelah hapus berhasil
            )
        }

        composable(Routes.ADD_PLANT) {
            AddPlantScreen(onPlantAdded = {
                navController.popBackStack()
            })
        }
    }
}
