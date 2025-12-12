package com.example.onlinestore.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.HiltViewModelFactory
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.onlinestore.ui.screens.auth.LoginScreen
import com.example.onlinestore.ui.screens.auth.RegisterScreen
import com.example.onlinestore.ui.screens.auth.SplashScreen
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import com.example.onlinestore.ui.screens.cart.CartScreen
import com.example.onlinestore.ui.screens.cart.viewmodel.CartViewModel
import com.example.onlinestore.ui.screens.checkout.CheckoutScreen
import com.example.onlinestore.ui.screens.favorites.FavoritesScreen
import com.example.onlinestore.ui.screens.favorites.viewmodel.FavoritesViewModel
import com.example.onlinestore.ui.screens.home.HomeScreen
import com.example.onlinestore.ui.screens.home.viewmodel.HomeViewModel
import com.example.onlinestore.ui.screens.orders.OrdersScreen
import com.example.onlinestore.ui.screens.orders.viewmodel.OrdersViewModel
import com.example.onlinestore.ui.screens.product_detail.ProductDetailScreen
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
                modifier = Modifier.fillMaxSize()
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
                modifier = Modifier.fillMaxSize()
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
                modifier = Modifier.fillMaxSize()
            )
        }

        composable(Destination.Cart.route) {
            val cartViewModel: CartViewModel = hiltViewModel()
            CartScreen(
                viewModel = cartViewModel,
                onCheckoutClick = {
                    navController.navigate(Destination.CreateOrder.route)
                },
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                },
                onBackClick = { navController.popBackStack() },
                onContinueShopping = {
                    navController.navigate(route = Destination.Home.route) {
                        popUpTo(Graphes.MAIN.route)
                            {saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(Destination.Profile.route) {
            val profileViewModel: ProfileViewModel = hiltViewModel()
            ProfileScreen(
                viewModel = profileViewModel,
                modifier = Modifier.fillMaxSize(),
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

        composable(Destination.EditProfile.route) {
            val editProfileViewModel: EditProfileViewModel = hiltViewModel()
            EditProfileScreen(
                viewModel = editProfileViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.Orders.route) {
            val viewModel: OrdersViewModel = hiltViewModel()
            OrdersScreen(
                viewModel = viewModel,
                onNavigateToOrderDetails = {},
                modifier = Modifier.fillMaxSize()
            )
        }

        composable(Destination.Favorites.route) {
            val viewModel: FavoritesViewModel = hiltViewModel()
            FavoritesScreen(
                viewModel=viewModel,
                onProductClick = { productId->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))},
                onBackClick = {navController.popBackStack() })
        }

        composable(
            route = Destination.ProductDetail.route,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""

            ProductDetailScreen(
                onBackClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(Destination.CreateOrder.route) {
            CheckoutScreen(
                onBackClick = { navController.popBackStack() },
                onOrderCreated = { orderId ->
                    //navController.navigate("order_success/$orderId")
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxSize()
            )
        }

    }
}

fun NavGraphBuilder.rootGraph(navController: NavController) {
    navigation(
        startDestination = Graphes.SPLASH.route,
        route = Graphes.ROOT.route
    ) {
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

        authGraph(navController)

        mainGraph(navController)
    }
}

