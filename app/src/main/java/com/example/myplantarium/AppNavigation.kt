package com.example.myplantarium

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myplantarium.model.Tanaman
import com.example.myplantarium.ui.screens.*
import com.google.gson.Gson

object Routes {
    const val LOGIN = "login"
    const val ADD_PLANT = "add_plant"
    const val EDIT_PLANT = "edit_plant/{plantId}"
    fun editPlant(plantId: String) = "edit_plant/$plantId"

    const val PLANT_LIST = "plant_list/{isAdmin}"
    fun plantList(isAdmin: Boolean) = "plant_list/$isAdmin"

    const val PLANT_DETAIL = "plant_detail/{isAdmin}/{tanamanJson}"
    fun plantDetail(isAdmin: Boolean, tanamanJson: String) = "plant_detail/$isAdmin/$tanamanJson"

    const val CHECKOUT = "checkout/{tanamanJson}"
    fun checkout(tanamanJson: String) = "checkout/$tanamanJson"

    const val PAYMENT_INSTRUCTION = "payment/{orderId}/{totalPrice}"
    fun paymentInstruction(orderId: String, totalPrice: Double) = "payment/$orderId/$totalPrice"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val gson = Gson()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = { role ->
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
                onNavigateToDetail = { tanaman ->
                    val tanamanJson = Uri.encode(gson.toJson(tanaman))
                    navController.navigate(Routes.plantDetail(isAdmin, tanamanJson))
                },
                onNavigateToAddPlant = {
                    navController.navigate(Routes.ADD_PLANT)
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
            val encodedJson = backStackEntry.arguments?.getString("tanamanJson")
            val tanamanJson = Uri.decode(encodedJson)
            val tanaman = gson.fromJson(tanamanJson, Tanaman::class.java)
            
            DetailScreen(
                initialTanaman = tanaman, 
                isAdmin = isAdmin,
                onBeliClick = {
                    val encodedItem = Uri.encode(gson.toJson(tanaman))
                    navController.navigate(Routes.checkout(encodedItem))
                },
                onDeleteSuccess = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() },
                onEditClick = {
                    navController.navigate(Routes.editPlant(tanaman.id_tanaman))
                }
            )
        }

        composable(Routes.ADD_PLANT) {
            AddPlantScreen(onPlantAdded = {
                navController.popBackStack()
            })
        }

        composable(
            route = Routes.EDIT_PLANT,
            arguments = listOf(navArgument("plantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId") ?: ""
            EditPlantScreen(
                plantId = plantId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CHECKOUT,
            arguments = listOf(navArgument("tanamanJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedJson = backStackEntry.arguments?.getString("tanamanJson")
            val tanamanJson = Uri.decode(encodedJson)
            val tanaman = gson.fromJson(tanamanJson, Tanaman::class.java)
            
            CheckoutScreen(
                tanaman = tanaman,
                onCheckoutSuccess = { orderId ->
                    navController.navigate(Routes.paymentInstruction(orderId, tanaman.harga))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.PAYMENT_INSTRUCTION,
            arguments = listOf(
                navArgument("orderId") { type = NavType.StringType },
                navArgument("totalPrice") { type = NavType.FloatType } // Harga sebagai Float
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            val totalPrice = backStackEntry.arguments?.getFloat("totalPrice")?.toDouble() ?: 0.0
            
            PaymentInstructionScreen(
                orderId = orderId,
                totalPrice = totalPrice,
                onFinish = {
                    // Kembali ke Katalog dan hapus riwayat navigasi checkout
                    navController.popBackStack(Routes.PLANT_LIST, inclusive = false)
                }
            )
        }
    }
}
