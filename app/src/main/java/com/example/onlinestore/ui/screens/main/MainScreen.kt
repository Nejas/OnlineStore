package com.example.onlinestore.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.onlinestore.ui.components.BottomNavigationBar
import com.example.onlinestore.ui.navigation.Destination

@Composable
fun MainScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    // Определяем, показывать ли BottomBar
    val shouldShowBottomBar = currentRoute in listOf(
        Destination.Home.route,
        Destination.Catalog.route,
        Destination.Cart.route,
        Destination.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar) {
                BottomNavigationBar(
                    navController = navController,
                    currentRoute = currentRoute
                )
            }
        }
    ) { paddingValues ->
        // ОДИН NavHost на все приложение - содержимое меняется в зависимости от текущего маршрута
        Box(modifier = modifier.padding(paddingValues)) {
            // Контент управляется через NavHost в rootGraph
            // Не нужно создавать здесь еще один NavHost!
        }
    }
}