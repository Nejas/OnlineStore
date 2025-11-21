// domain/repository/IAuthRepository.kt
package com.example.onlinestore.domain.repository
import com.example.onlinestore.domain.models.AuthResponse
import com.example.onlinestore.domain.models.User

interface IAuthRepository {
    suspend fun login(email: String, password: String): Result<AuthResponse>
    suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        middleName:String?,
        phone: String?
    ): Result<AuthResponse>
    suspend fun logout()
    fun getCurrentUser(): User?
    fun isLoggedIn(): Boolean
    suspend fun validateToken(): Boolean
    suspend fun refreshToken(): Result<String>

}