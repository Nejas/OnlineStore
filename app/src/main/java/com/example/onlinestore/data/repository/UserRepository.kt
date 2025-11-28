// 📁 data/repository/UserRepository.kt
package com.example.onlinestore.data.repository

import com.example.onlinestore.data.local.database.dao.UserDao
import com.example.onlinestore.data.local.datastore.UserPreferences
import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.data.remote.models.requests.UpdateUserRequest
import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.repository.IUserRepository
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val apiService: StoreApiService,
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) : IUserRepository {

    override suspend fun getUserProfile(userId: String): Resource<User> {
        return try {
            println("🟡 UserRepository: Getting user profile for ID: $userId")

            // Сначала пробуем получить из локального хранилища
            val localUser = userPreferences.getUser()?.toDomain()
            println("🟡 UserRepository: Local user: $localUser")

            val response = apiService.getUserProfile(userId)
            println("🟡 UserRepository: API response code: ${response.code()}")
            println("🟡 UserRepository: API response body: ${response.body()}")

            if (response.isSuccessful) {
                val userWrapper = response.body()
                val userResponse = userWrapper?.user

                userResponse?.let {
                    println("🟡 UserRepository: UserResponse from API: $it")
                    // Сохраняем пользователя в preferences
                    userPreferences.saveUser(it)
                    val domainUser = it.toDomain()
                    println("🟢 UserRepository: User converted to domain: $domainUser")
                    Resource.Success(domainUser)
                } ?: run {
                    println("🔴 UserRepository: User data is null in response")
                    // Если API вернул null, но есть локальные данные - используем их
                    localUser?.let { Resource.Success(it) }
                        ?: Resource.Error("Данные пользователя не найдены")
                }
            } else {
                println("🔴 UserRepository: API error: ${response.code()} - ${response.message()}")
                val errorBody = response.errorBody()?.string()
                println("🔴 UserRepository: Error body: $errorBody")

                // Если ошибка сети, возвращаем локальные данные
                localUser?.let {
                    println("🟡 UserRepository: Using local user data due to API error")
                    Resource.Success(it)
                } ?: Resource.Error("Ошибка загрузки профиля: ${response.code()}")
            }
        } catch (e: Exception) {
            println("🔴 UserRepository: Exception: ${e.message}")
            e.printStackTrace()
            // При exception тоже пробуем вернуть локальные данные
            val localUser = userPreferences.getUser()?.toDomain()
            localUser?.let { Resource.Success(it) }
                ?: Resource.Error(e.message ?: "Ошибка сети")
        }
    }

    override suspend fun updateUserProfile(
        userId: String,
        firstName: String,
        lastName: String,
        phone: String?
    ): Resource<User> {
        return try {
            println("🟡 UserRepository: Updating user profile for ID: $userId")
            println("🟡 UserRepository: New data - firstName: $firstName, lastName: $lastName, phone: $phone")

            val request = UpdateUserRequest(
                firstName = firstName,
                lastName = lastName,
                phone = phone
            )

            val response = apiService.updateUserProfile(userId, request)
            println("🟡 UserRepository: Update API response code: ${response.code()}")
            println("🟡 UserRepository: Update API response body: ${response.body()}")

            if (response.isSuccessful) {
                val userWrapper = response.body()
                val updatedUserResponse = userWrapper?.user

                updatedUserResponse?.let {
                    println("🟡 UserRepository: Updated UserResponse: $it")
                    // Обновляем пользователя в preferences
                    userPreferences.saveUser(it)
                    val domainUser = it.toDomain()
                    println("🟢 UserRepository: Profile updated successfully: $domainUser")
                    Resource.Success(domainUser)
                } ?: Resource.Error("Не удалось обновить профиль")
            } else {
                println("🔴 UserRepository: Update API error: ${response.code()} - ${response.message()}")
                val errorBody = response.errorBody()?.string()
                println("🔴 UserRepository: Update error body: $errorBody")
                Resource.Error("Ошибка обновления: ${response.code()}")
            }
        } catch (e: Exception) {
            println("🔴 UserRepository: Update Exception: ${e.message}")
            e.printStackTrace()
            Resource.Error(e.message ?: "Ошибка сети при обновлении")
        }
    }

    override suspend fun logout(): Resource<Boolean> {
        return try {
            println("🟡 UserRepository: Logging out...")
            // Очищаем локальные данные
            userDao.clearUserData()
            userPreferences.clear()
            println("🟢 UserRepository: Logout successful")
            Resource.Success(true)
        } catch (e: Exception) {
            println("🔴 UserRepository: Logout Exception: ${e.message}")
            Resource.Error(e.message ?: "Ошибка выхода")
        }
    }
}