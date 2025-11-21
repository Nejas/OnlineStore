package com.example.onlinestore.presentation.screens.auth.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.onlinestore.presentation.components.AuthForm
import com.example.onlinestore.presentation.components.AuthTextField // ← ИСПРАВЛЕННЫЙ ИМПОРТ
import com.example.onlinestore.presentation.components.PasswordTextField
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
                else -> {println("🔵 SCREEN: Other effect: $effect")}
            }

        }
    }

    AuthForm(
        modifier = modifier,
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
            label = "Email"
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
            }
        )
    }
}
// ✅ ИСПРАВЛЕННОЕ ПРЕВЬЮ БЕЗ ViewModel
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    OnlineStoreTheme {
        // Создаем статические данные для превью
        var email by remember { mutableStateOf("test@example.com") }
        var password by remember { mutableStateOf("password") }

        AuthForm(
            title = "Вход",
            submitButtonText = "Войти",
            isLoading = false,
            error = null,
            onSubmit = { /* ничего не делаем в превью */ },
            alternativeActionText = "Нет аккаунта? Зарегистрироваться",
            onAlternativeAction = { }
        ) {
            AuthTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email"
            )

            Spacer(modifier = Modifier.height(8.dp))

            PasswordTextField(
                value = password,
                onValueChange = { password = it },
                label = "Пароль",
                passwordVisible = true,
                onPasswordVisible = {}
            )
        }
    }
}

