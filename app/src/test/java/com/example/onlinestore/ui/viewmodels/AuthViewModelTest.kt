package com.example.onlinestore.ui.viewmodels

import com.example.onlinestore.domain.models.AuthResponse
import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.repository.IAuthRepository
import com.example.onlinestore.domain.usecases.auth.CheckAuthStatusUseCase
import com.example.onlinestore.domain.usecases.auth.LoginUseCase
import com.example.onlinestore.domain.usecases.auth.RegisterUseCase
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthEffect
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthIntent
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setup() {
        repository = FakeAuthRepository()
        viewModel = AuthViewModel(
            loginUseCase = LoginUseCase(repository),
            registerUseCase = RegisterUseCase(repository),
            checkAuthStatusUseCase = CheckAuthStatusUseCase(repository),
            authRepository = repository
        )
    }

    @After
    fun tearDown() {
        repository.loginResult = Result.success(authResponse)
    }

    @Test
    fun navigatesToMainOnSuccessfulLogin() = runTest {
        val effects = mutableListOf<AuthEffect>()
        val job = launch { viewModel.effect.toList(effects) }

        viewModel.onIntent(AuthIntent.Login("test@test.com", "password"))
        advanceUntilIdle()

        assertTrue(effects.any { it is AuthEffect.NavigationMain })
        assertTrue(viewModel.state.value.isLoggedIn)
        job.cancel()
    }

    @Test
    fun showsErrorOnLoginFailure() = runTest {
        repository.loginResult = Result.failure(Exception("Invalid credentials"))

        viewModel.onIntent(AuthIntent.Login("test@test.com", "wrong-password"))
        advanceUntilIdle()

        assertEquals("Invalid credentials", viewModel.state.value.error)
    }

    @Test
    fun updatesEmailAndPassword() {
        viewModel.onIntent(AuthIntent.UpdateEmail("new@test.com"))
        viewModel.onIntent(AuthIntent.UpdatePassword("secret"))

        assertEquals("new@test.com", viewModel.state.value.email)
        assertEquals("secret", viewModel.state.value.password)
    }

    private class FakeAuthRepository : IAuthRepository {
        var loginResult: Result<AuthResponse> = Result.success(authResponse)

        override suspend fun login(email: String, password: String): Result<AuthResponse> = loginResult

        override suspend fun register(
            email: String,
            password: String,
            firstName: String,
            lastName: String,
            middleName: String?,
            phone: String?
        ): Result<AuthResponse> = Result.success(authResponse)

        override suspend fun logout() = Unit
        override fun getCurrentUser(): User = authResponse.user
        override fun isLoggedIn(): Boolean = true
        override suspend fun validateToken(): Boolean = true
        override suspend fun refreshToken(): Result<String> = Result.success(authResponse.token)
    }

    private companion object {
        val authResponse = AuthResponse(
            token = "token",
            user = User(
                id = "1",
                email = "test@test.com",
                firstName = "Test",
                lastName = "User",
                role = "customer"
            )
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
