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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.onlinestore.ui.components.AuthForm
import com.example.onlinestore.ui.components.AuthTextField
import com.example.onlinestore.ui.components.PasswordTextField
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthEffect
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthIntent
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var middleName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AuthEffect.NavigationMain -> onNavigateToMain()
                else -> {}
            }
        }
    }
    Scaffold { innerPadding->
    AuthForm(
        modifier = modifier.padding(innerPadding),
        title = "Регистрация",
        submitButtonText = "Зарегистрироваться",
        isLoading = state.isLoading,
        error = validationError ?: state.error,
        onSubmit = {
            validationError = null
            if (password != confirmPassword) {
                validationError = "Пароли не совпадают"
                return@AuthForm
            }
            viewModel.onIntent(
                AuthIntent.Register(
                    email = email,
                    password = password,
                    firstName = firstName,
                    lastName = lastName,
                    middleName = middleName,
                    phone = phone.ifBlank { null }
                )
            )
        },
        alternativeActionText = "Уже есть аккаунт? Войти",
        onAlternativeAction = onNavigateToLogin
    ) {
        AuthTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = "Фамилия*"
        )
        Spacer(modifier = Modifier.height(4.dp)) // Уменьшили отступ
        AuthTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = "Имя*"
        )

        AuthTextField(
            value = middleName,
            onValueChange = { middleName = it },
            label = "Отчество"
        )

        Spacer(modifier = Modifier.height(4.dp)) // Уменьшили отступ

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email*"
        )

        Spacer(modifier = Modifier.height(4.dp)) // Уменьшили отступ

        AuthTextField(
            value = phone,
            onValueChange = { phone = it },
            label = "Телефон*"
        )

        Spacer(modifier = Modifier.height(4.dp)) // Уменьшили отступ

        PasswordTextField(
            value = password,
            onValueChange = { password = it },
            label = "Пароль*",
            passwordVisible = passwordVisible,
            onPasswordVisible = {passwordVisible = !passwordVisible}
        )

        Spacer(modifier = Modifier.height(4.dp)) // Уменьшили отступ

        PasswordTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Повторите пароль*",
            passwordVisible = confirmPasswordVisible,
            onPasswordVisible = {confirmPasswordVisible = !confirmPasswordVisible}
        )
    }
    }

}
