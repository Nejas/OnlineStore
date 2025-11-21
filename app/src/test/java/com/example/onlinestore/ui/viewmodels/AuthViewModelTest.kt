package com.example.onlinestore.ui.viewmodels

import com.example.onlinestore.domain.usecases.auth.LoginUseCase
import com.example.onlinestore.domain.usecases.auth.RegisterUseCase
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthEffect
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthIntent
import com.example.onlinestore.ui.screens.auth.viewmodel.AuthViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class AuthViewModelTest {

    private val loginUseCase: LoginUseCase = mock()
    private val registerUseCase: RegisterUseCase = mock()

    private lateinit var viewModel: AuthViewModel

    @Before
    fun setup() {
        viewModel = AuthViewModel(loginUseCase, registerUseCase)
    }

    @Test
    fun `should show loading when login starts`() = runTest {
        // Given
        whenever(loginUseCase(any(), any())).thenReturn(Result.success(mock()))

        // When
        viewModel.onIntent(AuthIntent.Login("test@test.com", "password"))

        // Then
        assertEquals(true, viewModel.state.value.isLoading)
    }

    @Test
    fun `should navigate to main on successful login`() = runTest {
        // Given
        whenever(loginUseCase(any(), any())).thenReturn(Result.success(mock()))
        val effects = mutableListOf<AuthEffect>()
        viewModel.effect.onEach { effects.add(it) }.launchIn(this)

        // When
        viewModel.onIntent(AuthIntent.Login("test@test.com", "password"))

        // Then
        testScheduler.advanceUntilIdle()
        assertTrue(effects.any { it is AuthEffect.NavigationMain })
    }

    @Test
    fun `should show error on login failure`() = runTest {
        // Given
        val errorMessage = "Invalid credentials"
        whenever(loginUseCase(any(), any())).thenReturn(Result.failure(Exception(errorMessage)))

        // When
        viewModel.onIntent(AuthIntent.Login("test@test.com", "password"))

        // Then
        assertEquals(errorMessage, viewModel.state.value.error)
    }
}