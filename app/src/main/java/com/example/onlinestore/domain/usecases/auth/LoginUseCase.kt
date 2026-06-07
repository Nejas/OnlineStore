// domain/usecases/auth/LoginUseCase.kt
package com.example.onlinestore.domain.usecases.auth

import com.example.onlinestore.domain.models.AuthResponse
import com.example.onlinestore.domain.repository.IAuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthResponse> {
        return try {
            val result = authRepository.login(email, password)
            if (result.isSuccess) {
                Result.success(result.getOrThrow())
            } else {
                val exception = result.exceptionOrNull()
                Result.failure(exception ?: Exception("Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
