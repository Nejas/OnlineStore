// 📁 ui/navigation/NavGraph.kt
package com.example.onlinestore.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.onlinestore.presentation.screens.cart.viewmodel.CartViewModel
import com.example.onlinestore.ui.screens.auth.LoginScreen
import com.example.onlinestore.ui.screens.auth.RegisterScreen
import com.example.onlinestore.ui.screens.auth.SplashScreen
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import com.example.onlinestore.ui.screens.cart.CartScreen
import com.example.onlinestore.ui.screens.catalog.CatalogScreen
import com.example.onlinestore.ui.screens.home.HomeScreen
import com.example.onlinestore.ui.screens.home.viewmodel.HomeViewModel
import com.example.onlinestore.ui.screens.profile.ProfileScreen
import com.example.onlinestore.ui.screens.profile.edit.EditProfileScreen
import com.example.onlinestore.ui.screens.profile.viewmodel.ProfileViewModel
import com.example.onlinestore.ui.screens.profile.edit.viewmodel.EditProfileViewModel

fun NavGraphBuilder.authGraph(navController: NavController) {
    navigation(
        startDestination = Destination.Login.route,
        route = Graphes.AUTH.route
    ) {
        composable(Destination.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegister = { navController.navigate(Destination.Register.route) },
                onNavigateToMain = {
                    navController.navigate(Graphes.MAIN.route) {
                        popUpTo(Graphes.AUTH.route) { inclusive = true }
                    }
                },
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            )
        }

        composable(Destination.Register.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            RegisterScreen(
                viewModel = viewModel,
                onNavigateToLogin = { navController.navigate(Destination.Login.route) },
                onNavigateToMain = {
                    navController.navigate(Graphes.MAIN.route) {
                        popUpTo(Graphes.AUTH.route) { inclusive = true }
                    }
                },
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            )
        }
    }
}

fun NavGraphBuilder.mainGraph(navController: NavController) {
    navigation(
        startDestination = Destination.Home.route,
        route = Graphes.MAIN.route
    ) {
        composable(Destination.Home.route) {
            val homeViewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = homeViewModel,
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                },
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            )
        }

        composable(Destination.Catalog.route) {
            CatalogScreen(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(Destination.Cart.route) {
            val cartViewModel: CartViewModel = hiltViewModel()
            CartScreen(
                viewModel = cartViewModel,
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                onCheckoutClick = {
                    //navController.navigate(Destination.Checkout.route)
                },
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(Destination.Profile.route) {
            val profileViewModel: ProfileViewModel = hiltViewModel()
            ProfileScreen(
                viewModel = profileViewModel,
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                onEditProfileClick = {
                    navController.navigate(Destination.EditProfile.route)
                },
                onOrdersClick = {
                    navController.navigate(Destination.Orders.route)
                },
                onFavoritesClick = {
                    navController.navigate(Destination.Favorites.route)
                },
                onAddressesClick = {
                    //navController.navigate(Destination.Addresses.route)
                },
                onSettingsClick = {
                    //navController.navigate(Destination.Settings.route)
                },
                onLogout = {
                    navController.navigate(Graphes.AUTH.route) {
                        popUpTo(Graphes.ROOT.route) { inclusive = true }
                    }
                }
            )
        }

        // Детальные экраны профиля
        composable(Destination.EditProfile.route) {
            val editProfileViewModel: EditProfileViewModel = hiltViewModel()
            EditProfileScreen(
                viewModel = editProfileViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.Orders.route) {
            // TODO: Реализовать OrdersScreen
            androidx.compose.material3.Text(
                "Экран заказов",
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            )
        }

        composable(Destination.Favorites.route) {
            // TODO: Реализовать FavoritesScreen
            androidx.compose.material3.Text(
                "Экран избранного",
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            )
        }





        // Детальные экраны продуктов
        composable(
            route = Destination.ProductDetail.route,
            arguments = listOf(
                androidx.navigation.navArgument("productId") {
                    type = androidx.navigation.NavType.StringType
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            // TODO: Реализовать ProductDetailScreen
            androidx.compose.material3.Text(
                "Детали продукта: $productId",
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            )
        }


    }
}

fun NavGraphBuilder.rootGraph(navController: NavController) {
    navigation(
        startDestination = Graphes.SPLASH.route,
        route = Graphes.ROOT.route
    ) {
        // Splash Screen
        composable(Graphes.SPLASH.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateToMain = {
                    navController.navigate(Graphes.MAIN.route) {
                        popUpTo(Graphes.ROOT.route) { inclusive = true }
                    }
                },
                onNavigateToAuth = {
                    navController.navigate(Graphes.AUTH.route) {
                        popUpTo(Graphes.ROOT.route) { inclusive = true }
                    }
                }
            )
        }

        // Auth Graph
        authGraph(navController)

        // Main Graph with BottomBar
        mainGraph(navController)
    }
}

