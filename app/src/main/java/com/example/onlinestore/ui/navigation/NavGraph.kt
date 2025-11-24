package com.example.onlinestore.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.onlinestore.presentation.screens.auth.ui.LoginScreen
import com.example.onlinestore.presentation.screens.cart.viewmodel.CartViewModel
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import com.example.onlinestore.ui.screens.auth.RegisterScreen
import com.example.onlinestore.ui.screens.auth.SplashScreen
import com.example.onlinestore.ui.screens.cart.CartScreen
import com.example.onlinestore.ui.screens.catalog.CatalogScreen
import com.example.onlinestore.ui.screens.home.HomeScreen
import com.example.onlinestore.ui.screens.home.viewmodel.HomeViewModel
import com.example.onlinestore.ui.screens.profile.ProfileScreen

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

        composable(Destination.Catalog.route) {
           // val catalogViewModel: CatalogViewModel = hiltViewModel()
            CatalogScreen(
                //viewModel = catalogViewModel,
                modifier = Modifier,
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(Destination.Cart.route) {
            val cartViewModel: CartViewModel = hiltViewModel()
            CartScreen(
                viewModel = cartViewModel,
                modifier = Modifier,
                onCheckoutClick = {
                    navController.navigate(Destination.Checkout.route)
                },
                onProductClick = { productId ->
                    navController.navigate(Destination.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(Destination.Profile.route) {
            //val profileViewModel: ProfileViewModel = hiltViewModel()
            ProfileScreen(
                //viewModel = profileViewModel,
                modifier = Modifier,
                onEditProfileClick = {
                    navController.navigate(Destination.EditProfile.route)
                },
                onOrdersClick = {
                    navController.navigate(Destination.Orders.route)
                },
 /*               onLogout = {
                    navController.navigate(Graphes.AUTH.route) {
                        popUpTo(Graphes.ROOT.route) { inclusive = true }
                    }
                }*/
            )
        }

/*
        // Детальные экраны (без BottomBar)
        composable(Destination.ProductDetail.route) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            //val productViewModel: ProductViewModel = hiltViewModel()
            ProductDetailScreen(
                viewModel = productViewModel,
                productId = productId ?: "",
                modifier = Modifier,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Destination.Checkout.route) {
            val checkoutViewModel: CheckoutViewModel = hiltViewModel()
            CheckoutScreen(
                viewModel = checkoutViewModel,
                modifier = Modifier,
                onBackClick = { navController.popBackStack() },
                onOrderComplete = {
                    navController.navigate(Destination.Orders.route) {
                        popUpTo(Graphes.MAIN.route) { inclusive = false }
                    }
                }
            )
        }
*/

        // Добавьте остальные детальные экраны...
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
