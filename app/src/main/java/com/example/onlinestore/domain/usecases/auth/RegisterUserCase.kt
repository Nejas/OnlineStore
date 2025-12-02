package com.example.onlinestore.domain.usecases.auth

import com.example.onlinestore.domain.models.AuthResponse
import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.repository.IAuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
private val authRepository: IAuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        middleName: String? = null,
        phone: String? = null
    ): Result<AuthResponse> {

        println("🟡 USE_CASE: === REGISTER USECASE START ===")
        val result = authRepository.register(email, password, firstName, lastName, middleName, phone)
        println("🟡 USE_CASE: Repository result - isSuccess: ${result.isSuccess}")
        return result
    }
}