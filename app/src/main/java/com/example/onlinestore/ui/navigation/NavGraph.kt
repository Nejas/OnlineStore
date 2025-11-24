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
        // Основные табы (с BottomBar)
        composable(Destination.Home.route) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Home Screen - TODO: Implement")
            }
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
    /*// Детальные экраны (показываются без BottomBar)
    composable(Destination.ProductDetail.route) { backStackEntry ->
        val productId = backStackEntry.arguments?.getString("productId")
        ProductDetailScreen(
            modifier = modifier,
            productId = productId ?: "",
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(Destination.Checkout.route) {
        CheckoutScreen(
            modifier = modifier,
            onBackClick = { navController.popBackStack() },
            onOrderComplete = {
                navController.navigate(Destination.Cart.route) {
                    popUpTo(Destination.Cart.route) { inclusive = true }
                }
            }
        )
    }

    composable(Destination.EditProfile.route) {
        EditProfileScreen(
            modifier = modifier,
            onBackClick = { navController.popBackStack() },
            onSaveClick = { navController.popBackStack() }
        )
    }

    composable(Destination.Orders.route) {
        OrdersScreen(
            modifier = modifier,
            onBackClick = { navController.popBackStack() },
            onOrderClick = { orderId ->
                navController.navigate(Destination.OrderDetail.createRoute(orderId))
            }
        )
    }

    composable(Destination.Favorites.route) {
        FavoritesScreen(
            modifier = modifier,
            onBackClick = { navController.popBackStack() },
            onProductClick = { productId ->
                navController.navigate(Destination.ProductDetail.createRoute(productId))
            }
        )
    }

    composable(Destination.Addresses.route) {
        AddressesScreen(
            modifier = modifier,
            onBackClick = { navController.popBackStack() }
        )
    }

    composable(Destination.OrderDetail.route) { backStackEntry ->
        val orderId = backStackEntry.arguments?.getString("orderId")
        OrderDetailScreen(
            modifier = modifier,
            orderId = orderId ?: "",
            onBackClick = { navController.popBackStack() }
        )
    }
}*/
/*fun NavGraphBuilder.mainGraph(navController: NavHostController) {
    navigation(
        startDestination = "main_screen",
        route = Graphes.MAIN.route
    ) {
        // Главный экран с BottomNavigation
        composable("main_screen") {
            MainScreen(navController = navController)
        }

        // Product Detail Screen
        composable(
            route = Destination.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ProductDetailPlaceholder(
                productId = productId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Category Screen
        composable(
            route = Destination.Category.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            CategoryPlaceholder(
                categoryId = categoryId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Search Screen
        composable(Destination.Search.route) {
            SearchPlaceholder(
                onBackClick = { navController.popBackStack() },
                {}
            )
        }

        // Checkout Screen
        composable(Destination.Checkout.route) {
            CheckoutPlaceholder(
                onBackClick = { navController.popBackStack() },
                {}
            )
        }

        // Edit Profile Screen
        composable(Destination.EditProfile.route) {
            EditProfilePlaceholder(
                onBackClick = { navController.popBackStack() },
                {}
            )
        }

        // Orders Screen
        composable(Destination.Orders.route) {
            OrdersPlaceholder(
                onBackClick = { navController.popBackStack() },
                {}
            )
        }

        // Order Detail Screen
        composable(
            route = Destination.OrderDetail.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderDetailPlaceholder(
                orderId = orderId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Favorites Screen
        composable(Destination.Favorites.route) {
            FavoritesPlaceholder(
                onBackClick = { navController.popBackStack() },
                {}
            )
        }

        // Addresses Screen
        composable(Destination.Addresses.route) {
            AddressesPlaceholder(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Settings Screen
        composable(Destination.Settings.route) {
            SettingsPlaceholder(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

// Временные placeholder-экраны (удалите после реализации реальных экранов)

@Composable
fun ProductDetailPlaceholder(productId: String, onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Product Detail: $productId")
    }
}

@Composable
fun CategoryPlaceholder(categoryId: String, onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Category: $categoryId")
    }
}

@Composable
fun SearchPlaceholder(onBackClick: () -> Unit, onProductClick: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Search Screen")
    }
}

@Composable
fun CheckoutPlaceholder(onBackClick: () -> Unit, onOrderComplete: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Checkout Screen")
    }
}

@Composable
fun EditProfilePlaceholder(onBackClick: () -> Unit, onSaveSuccess: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Edit Profile")
    }
}

@Composable
fun OrdersPlaceholder(onBackClick: () -> Unit, onOrderClick: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Orders Screen")
    }
}

@Composable
fun OrderDetailPlaceholder(orderId: String, onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Order Detail: $orderId")
    }
}

@Composable
fun FavoritesPlaceholder(onBackClick: () -> Unit, onProductClick: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Favorites Screen")
    }
}

@Composable
fun AddressesPlaceholder(onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Addresses Screen")
    }
}

@Composable
fun SettingsPlaceholder(onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Settings Screen")
    }
}*/