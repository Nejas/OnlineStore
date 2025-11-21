package com.example.onlinestore.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import com.example.onlinestore.ui.theme.OnlineStoreTheme

@Composable
fun MainApp(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    var isCheckingAuth by remember { mutableStateOf(true) }
    var startDestination by remember { mutableStateOf(Graphes.AUTH.route) }

    // Проверяем авторизацию при запуске
    LaunchedEffect(Unit) {
        val isAuthenticated = authViewModel.checkAuthStatus()

        if (isAuthenticated) {
            startDestination = Graphes.MAIN.route
        } else {
            startDestination = Graphes.AUTH.route
        }
        isCheckingAuth = false
    }

    // Показываем загрузку во время проверки
    if (isCheckingAuth) {
        OnlineStoreTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    OnlineStoreTheme {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            authGraph(navController)
            mainGraph(navController)
        }
    }
}