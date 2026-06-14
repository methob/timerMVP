package com.free.jonathan.timermvp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.free.jonathan.timermvp.ui.AddMvpScreen
import com.free.jonathan.timermvp.ui.HomeScreen
import com.free.jonathan.timermvp.ui.MvpViewModel

@Composable
fun AppNavHost(
    viewModel: MvpViewModel
) {

    val nav =
        rememberNavController()

    NavHost(
        navController = nav,
        startDestination = "home"
    ) {

        composable("home") {

            HomeScreen(
                viewModel = viewModel,
                onAddClick = {
                    nav.navigate("add")
                }
            )
        }

        composable("add") {

            AddMvpScreen(
                viewModel = viewModel,
                onBack = {
                    nav.popBackStack()
                }
            )
        }
    }
}