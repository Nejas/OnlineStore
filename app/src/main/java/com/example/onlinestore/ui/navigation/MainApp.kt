package com.example.onlinestore.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.example.onlinestore.ui.components.BottomNavigationBar

import com.example.onlinestore.ui.theme.OnlineStoreTheme

@Composable
fun MainApp(
    navController: NavHostController = rememberNavController()
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val shouldShowBottomBar = currentRoute in listOf(
        Destination.Home.route,
        Destination.Catalog.route,
        Destination.Cart.route,
        Destination.Profile.route
    )

    OnlineStoreTheme {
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
            // NavHost прямо здесь
            NavHost(
                navController = navController,
                startDestination = Graphes.ROOT.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                rootGraph(navController)
            }
        }
    }
}

