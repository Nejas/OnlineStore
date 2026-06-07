package com.example.onlinestore.domain.usecases

import com.example.onlinestore.domain.models.AuthResponse
import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.repository.IAuthRepository
import com.example.onlinestore.domain.usecases.auth.LoginUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    private val authResponse = AuthResponse(
        token = "token",
        user = User(
            id = "1",
            email = "test@test.com",
            firstName = "Test",
            lastName = "User",
            role = "customer"
        )
    )

    @Test
    fun callsRepositoryWithCorrectParameters() = runTest {
        val repository = FakeAuthRepository(Result.success(authResponse))
        val loginUseCase = LoginUseCase(repository)

        loginUseCase("test@test.com", "password")

        assertEquals("test@test.com", repository.lastEmail)
        assertEquals("password", repository.lastPassword)
    }

    @Test
    fun returnsSuccessWhenRepositorySucceeds() = runTest {
        val loginUseCase = LoginUseCase(FakeAuthRepository(Result.success(authResponse)))

        val result = loginUseCase("test@test.com", "password")

        assertTrue(result.isSuccess)
    }

    @Test
    fun returnsFailureWhenRepositoryFails() = runTest {
        val loginUseCase = LoginUseCase(FakeAuthRepository(Result.failure(Exception("Network error"))))

        val result = loginUseCase("test@test.com", "password")

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    private class FakeAuthRepository(
        private val loginResult: Result<AuthResponse>
    ) : IAuthRepository {
        var lastEmail: String? = null
        var lastPassword: String? = null

        override suspend fun login(email: String, password: String): Result<AuthResponse> {
            lastEmail = email
            lastPassword = password
            return loginResult
        }

        override suspend fun register(
            email: String,
            password: String,
            firstName: String,
            lastName: String,
            middleName: String?,
            phone: String?
        ): Result<AuthResponse> = loginResult

        override suspend fun logout() = Unit
        override fun getCurrentUser(): User? = null
        override fun isLoggedIn(): Boolean = false
        override suspend fun validateToken(): Boolean = false
        override suspend fun refreshToken(): Result<String> = Result.failure(Exception("Not implemented"))
    }
}
