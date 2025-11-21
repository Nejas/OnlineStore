package com.example.onlinestore.domain.usecases.auth

import com.example.onlinestore.domain.repository.IAuthRepository
import javax.inject.Inject

class CheckAuthStatusUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    suspend operator fun invoke(): Boolean {
        return authRepository.validateToken()
    }
}