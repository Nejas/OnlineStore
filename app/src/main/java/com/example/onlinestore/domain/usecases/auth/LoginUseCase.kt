// domain/usecases/auth/LoginUseCase.kt
package com.example.onlinestore.domain.usecases.auth

import com.example.onlinestore.domain.models.AuthResponse
import com.example.onlinestore.domain.repository.IAuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthResponse> {
        println("🟡 USE_CASE: === LOGIN USECASE START ===")
        return try {
            val result = authRepository.login(email, password)
            println("🟡 USE_CASE: Repository result - isSuccess: ${result.isSuccess}")

            if (result.isSuccess) {
                val authResponse = result.getOrThrow()
                println("🟢 USE_CASE: Login SUCCESS, user: ${authResponse.user.email}")
                Result.success(authResponse)
            } else {
                val exception = result.exceptionOrNull()
                println("🔴 USE_CASE: Repository failed: ${exception?.message}")
                Result.failure(exception ?: Exception("Login failed"))
            }
        } catch (e: Exception) {
            println("🔴 USE_CASE: Exception: ${e.message}")
            Result.failure(e)
        }
    }
}