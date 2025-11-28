package com.example.onlinestore.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.onlinestore.ui.components.BottomNavigationBar
import com.example.onlinestore.ui.theme.OnlineStoreTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    navController: NavHostController = rememberNavController()
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val currentDestination: Destination? = when (currentRoute) {
        Destination.Home.route -> Destination.Home
        Destination.Catalog.route -> Destination.Catalog
        Destination.Cart.route -> Destination.Cart
        Destination.Profile.route -> Destination.Profile
        Destination.ProductDetail.route -> Destination.ProductDetail
        Destination.EditProfile.route -> Destination.EditProfile
        Destination.Orders.route -> Destination.Orders
        Destination.Favorites.route -> Destination.Favorites
        Destination.Login.route -> Destination.Login
        Destination.Register.route -> Destination.Register
        else -> null
    }

    val showExitButton = currentDestination?.route == Destination.Profile.route
    val shouldShowBar = currentDestination?.visibleBottomBar ?: false
    val title: String = currentDestination?.title ?: ""

    OnlineStoreTheme {
        Scaffold(
            topBar = {
                if (shouldShowBar) {
                    TopAppBar(
                        title = {
                            Text(text = title, style = MaterialTheme.typography.titleMedium)
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.height(100.dp)
                    )
                }
            },
            bottomBar = {
                if (shouldShowBar) {
                    BottomNavigationBar(
                        navController = navController,
                        currentRoute = currentRoute,
                        modifier = Modifier.height(90.dp)
                    )
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Graphes.ROOT.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                rootGraph(navController)
            }
        }
    }
}