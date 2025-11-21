package com.example.onlinestore.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.onlinestore.presentation.screens.auth.ui.LoginScreen
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import com.example.onlinestore.ui.screens.auth.RegisterScreen
import com.example.onlinestore.ui.screens.main.MainScreen

fun NavGraphBuilder.authGraph(
    navController: NavController,

    ) {

    navigation(
        startDestination = Destination.Login.route,
        route = Graphes.AUTH.route
    ) {
        composable(Destination.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(viewModel=viewModel,
                {navController.navigate(Destination.Register.route)},
                {
                    navController.navigate(Graphes.MAIN.route)
                    {popUpTo(Graphes.AUTH.route)
                        { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxSize())
        }

        composable(Destination.Register.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            RegisterScreen(viewModel=viewModel,
                {navController.navigate(Destination.Login.route)},
                {navController.navigate(Graphes.MAIN.route)
                    {popUpTo(Graphes.AUTH.route)
                        { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxSize())
        }
    }
}

fun NavGraphBuilder.mainGraph(navController: NavController) {
    navigation(
        startDestination = Destination.Main.route,
        route = Graphes.MAIN.route
    ) {
        composable(route = Destination.Main.route){
            MainScreen(modifier = Modifier.fillMaxSize())
        }
/*        // Main Screen with Bottom Navigation
        composable(Destination.Home.route) {
            HomeScreen(
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                },
                onCategoryClick = { categoryId ->
                    navController.navigate(Destination.Category.createRoute(categoryId))
                },
                onSearchClick = { navController.navigate(Destination.Search.route) },
                onSeeAllProductsClick = {
                    navController.navigate(Destination.ProductList.createRoute("all"))
                }
            )
        }

        composable(Destination.Catalog.route) {
            CatalogScreen(
                onCategoryClick = { categoryId ->
                    navController.navigate(Destination.Category.createRoute(categoryId))
                },
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(Destination.Cart.route) {
            CartScreen(
                onCheckoutClick = { navController.navigate(Destination.Checkout.route) },
                onContinueShopping = { navController.navigate(Destination.Home.route) },
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(Destination.Profile.route) {
            ProfileScreen(
                onEditProfileClick = { navController.navigate(Destination.EditProfile.route) },
                onOrdersClick = { navController.navigate(Destination.Orders.route) },
                onAddressesClick = { navController.navigate(Destination.Addresses.route) },
                onFavoritesClick = { navController.navigate(Destination.Favorites.route) },
                onSettingsClick = { navController.navigate(Destination.Settings.route) },
                onLoginClick = {
                    navController.navigate(Destination.Login.route) {
                        popUpTo(Destination.Main.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Destination.Favorites.route) {
            FavoritesScreen(
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Product Details
        composable(
            route = Destination.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ProductDetailScreen(
                productId = productId,
                onBackClick = { navController.popBackStack() },
                onAddToCart = { *//* Handle add to cart *//* },
                onBuyNow = { navController.navigate(Destination.Checkout.route) }
            )
        }

        // Category Products
        composable(
            route = Destination.Category.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            CategoryScreen(
                categoryId = categoryId,
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Product List
        composable(
            route = Destination.ProductList.route,
            arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            ProductListScreen(
                categoryName = categoryName,
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Checkout Flow
        composable(Destination.Checkout.route) {
            CheckoutScreen(
                onOrderSuccess = { orderId ->
                    navController.navigate(Destination.OrderDetail.createRoute(orderId)) {
                        popUpTo(Destination.Home.route) { inclusive = false }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Orders
        composable(Destination.Orders.route) {
            OrdersScreen(
                onOrderClick = { orderId ->
                    navController.navigate(Destination.OrderDetail.createRoute(orderId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Destination.OrderDetail.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderDetailScreen(
                orderId = orderId,
                onTrackOrder = { orderId ->
                    navController.navigate(Destination.OrderTracking.createRoute(orderId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Destination.OrderTracking.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderTrackingScreen(
                orderId = orderId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Profile Sections
        composable(Destination.EditProfile.route) {
            EditProfileScreen(
                onSaveSuccess = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.Addresses.route) {
            AddressesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Search
        composable(Destination.Search.route) {
            SearchScreen(
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }*/
    }
}