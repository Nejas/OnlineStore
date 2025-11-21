package com.example.onlinestore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.onlinestore.ui.theme.OnlineStoreTheme

@Composable
fun MainApp(
    navController: NavHostController = rememberNavController()
) {


    OnlineStoreTheme {
        NavHost(
            navController = navController,
            startDestination = Graphes.AUTH.route
        ) {
            authGraph(navController)


            mainGraph(navController)
        }
    }
}