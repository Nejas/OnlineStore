// data/repository/AuthRepository.kt
package com.example.onlinestore.data.repository

import com.example.onlinestore.data.local.datastore.UserPreferences
import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.data.remote.models.requests.LoginRequest
import com.example.onlinestore.data.remote.models.requests.RegisterRequest
import com.example.onlinestore.domain.models.AuthResponse
import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.repository.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val apiService: StoreApiService,
    private val preferences: UserPreferences
) : IAuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthResponse> {
        println("🟡 REPOSITORY: === LOGIN START ===")
        return try {
            println("🟡 REPOSITORY: Making API call...")
            val response = apiService.login(LoginRequest(email, password))
            println("🟡 REPOSITORY: Response code: ${response.code()}, isSuccess: ${response.isSuccessful}")

            if (response.isSuccessful) {
                val loginResponse = response.body() // ← Получаем LoginResponse напрямую
                println("🟡 REPOSITORY: LoginResponse received: ${loginResponse != null}")

                if (loginResponse != null) {
                    println("🟢 REPOSITORY: Login SUCCESS, token: ${loginResponse.token.take(10)}..., user: ${loginResponse.user.email}")

                    preferences.saveToken(loginResponse.token)
                    val authResponse = loginResponse.toDomain()
                    println("🟢 REPOSITORY: Returning AuthResponse")
                    Result.success(authResponse)
                } else {
                    println("🔴 REPOSITORY: LoginResponse is null")
                    Result.failure(Exception("Empty response from server"))
                }
            } else {
                val error = "HTTP ${response.code()}: ${response.message()}"
                println("🔴 REPOSITORY: HTTP error: $error")
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            println("🔴 REPOSITORY: Exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        middleName:String?,
        phone: String?
    ): Result<AuthResponse> {
        return try {
            val request = RegisterRequest(
                email = email,
                password = password,
                firstName = firstName,
                lastName = lastName,
                middleName = middleName,
                phone = phone
            )
            val response = apiService.register(request)

            if (response.isSuccessful) {
                val loginResponse = response.body() // ← Получаем LoginResponse напрямую
                if (loginResponse != null) {
                    // Сохраняем токен
                    preferences.saveToken(loginResponse.token)
                    Result.success(loginResponse.toDomain())
                } else {
                    Result.failure(Exception("Empty response from server"))
                }
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        preferences.clear()
    }

    override fun getCurrentUser(): User? {
        // TODO: Реализовать получение пользователя из preferences
        return null
    }

    override fun isLoggedIn(): Boolean {
        return preferences.getToken().isNotEmpty()
    }

    override suspend fun refreshToken(): Result<String> {
        // TODO: Implement token refresh
        return Result.failure(Exception("Not implemented"))
    }
}