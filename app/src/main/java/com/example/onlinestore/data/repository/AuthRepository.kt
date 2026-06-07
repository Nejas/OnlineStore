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
        return runCatching {
            val response = apiService.login(LoginRequest(email, password))
            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code()}: ${response.message()}")
            }

            val body = response.body() ?: throw Exception("Empty response from server")
            preferences.saveUser(body.user)
            preferences.saveToken(body.token)
            body.toDomain()
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        middleName: String?,
        phone: String?
    ): Result<AuthResponse> {
        return runCatching {
            val request = RegisterRequest(
                email = email,
                password = password,
                firstName = firstName,
                lastName = lastName,
                middleName = middleName,
                phone = phone
            )
            val response = apiService.register(request)
            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code()}: ${response.message()}")
            }

            val body = response.body() ?: throw Exception("Empty response from server")
            preferences.saveToken(body.token)
            preferences.saveUser(body.user)
            body.toDomain()
        }
    }

    override suspend fun logout() {
        preferences.clear()
    }

    override fun getCurrentUser(): User? {
        return preferences.getUser()?.toDomain()
    }

    override fun isLoggedIn(): Boolean {
        return preferences.getToken().isNotEmpty() && preferences.getUser() != null
    }

    override suspend fun validateToken(): Boolean {
        val token = preferences.getToken()
        val user = preferences.getUser()
        if (token.isEmpty() || user == null) return false

        return try {
            val response = apiService.validateToken()
            when {
                response.isSuccessful -> {
                    val body = response.body() ?: return false
                    preferences.saveToken(body.token)
                    preferences.saveUser(body.user)
                    true
                }
                response.code() == 401 || response.code() == 403 -> {
                    preferences.clear()
                    false
                }
                else -> true
            }
        } catch (_: Exception) {
            true
        }
    }

    override suspend fun refreshToken(): Result<String> {
        return Result.failure(Exception("Token refresh is not supported by the API"))
    }
}
