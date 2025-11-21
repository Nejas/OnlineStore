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
        phone: String? = null
    ): Result<AuthResponse> {
        return authRepository.register(
            email = email,
            password = password,
            firstName = firstName,
            lastName = lastName,
            phone = phone
        )
    }
}