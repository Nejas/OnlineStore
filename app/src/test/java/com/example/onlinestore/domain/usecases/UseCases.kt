package com.example.onlinestore.domain.usecases

import com.example.onlinestore.domain.repository.IAuthRepository
import com.example.onlinestore.domain.usecases.auth.LoginUseCase
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class LoginUseCaseTest {

    private val authRepository: IAuthRepository = mock()
    private val loginUseCase = LoginUseCase(authRepository)

    @Test
    fun `should call repository with correct parameters`() = runTest {
        // Given
        val email = "test@test.com"
        val password = "password"

        whenever(authRepository.login(email, password)).thenReturn(Result.success(mock()))

        // When
        loginUseCase(email, password)

        // Then
        verify(authRepository).login(email, password)
    }

    @Test
    fun `should return success when repository succeeds`() = runTest {
        // Given
        whenever(authRepository.login(any(), any())).thenReturn(Result.success(mock()))

        // When
        val result = loginUseCase("test@test.com", "password")

        // Then
        assertTrue(result.isSuccess)
    }

    @Test
    fun `should return failure when repository fails`() = runTest {
        // Given
        val error = Exception("Network error")
        whenever(authRepository.login(any(), any())).thenReturn(Result.failure(error))

        // When
        val result = loginUseCase("test@test.com", "password")

        // Then
        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }
}