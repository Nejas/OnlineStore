package com.example.onlinestore.ui.screens.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.onlinestore.ui.components.AuthForm
import com.example.onlinestore.ui.components.AuthTextField
import com.example.onlinestore.ui.components.PasswordTextField
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthEffect
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthIntent
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import com.example.onlinestore.ui.theme.OnlineStoreTheme

@Composable
fun LoginScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onNavigateToRegister: () -> Unit = {},
    onNavigateToMain: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        println("🔵 SCREEN: Starting effect collector")
        viewModel.effect.collect { effect ->
            println("🔵 SCREEN: Effect received: $effect")
            when (effect) {
                is AuthEffect.NavigationMain -> {
                    println("🟢 SCREEN: Navigating to main screen!")
                    onNavigateToMain()
                }

                else -> {
                    println("🔵 SCREEN: Other effect: $effect")
                }
            }

        }
    }
    Scaffold { innerPadding ->
    AuthForm(
        modifier = modifier.padding(innerPadding),
        title = "Вход",
        submitButtonText = "Войти",
        isLoading = state.isLoading,
        error = state.error,
        onSubmit = {
            viewModel.onIntent(
                AuthIntent.Login(
                    email = state.email,
                    password = state.password
                )
            )
        },
        alternativeActionText = "Нет аккаунта? Зарегистрироваться",
        onAlternativeAction = onNavigateToRegister
    ) {
        AuthTextField(
            value = state.email,
            onValueChange = { email ->
                viewModel.onIntent(AuthIntent.UpdateEmail(email))
            },
            label = "Email",
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(8.dp))

        PasswordTextField(
            value = state.password,
            onValueChange = { password ->
                viewModel.onIntent(AuthIntent.UpdatePassword(password))
            },
            label = "Пароль",
            passwordVisible = state.isPasswordVisible,
            onPasswordVisible = {
                viewModel.onIntent(AuthIntent.TogglePasswordVisibility)
            },
            enabled = !state.isLoading
        )
    }
}
}

