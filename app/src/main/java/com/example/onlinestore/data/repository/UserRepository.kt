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

            // Сначала пробуем получить из локального хранилища
            val localUser = userPreferences.getUser()?.toDomain()

            val response = apiService.getUserProfile(userId)

            if (response.isSuccessful) {
                val userWrapper = response.body()
                val userResponse = userWrapper?.user

                userResponse?.let {
                    // Сохраняем пользователя в preferences
                    userPreferences.saveUser(it)
                    val domainUser = it.toDomain()
                    Resource.Success(domainUser)
                } ?: run {
                    // Если API вернул null, но есть локальные данные - используем их
                    localUser?.let { Resource.Success(it) }
                        ?: Resource.Error("Данные пользователя не найдены")
                }
            } else {
                localUser?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Ошибка загрузки профиля: ${response.code()}")
            }
        } catch (e: Exception) {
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

            val request = UpdateUserRequest(
                firstName = firstName,
                lastName = lastName,
                phone = phone
            )

            val response = apiService.updateUserProfile(userId, request)

            if (response.isSuccessful) {
                val userWrapper = response.body()
                val updatedUserResponse = userWrapper?.user

                updatedUserResponse?.let {
                    // Обновляем пользователя в preferences
                    userPreferences.saveUser(it)
                    val domainUser = it.toDomain()
                    Resource.Success(domainUser)
                } ?: Resource.Error("Не удалось обновить профиль")
            } else {
                Resource.Error("Ошибка обновления: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка сети при обновлении")
        }
    }

    override suspend fun logout(): Resource<Boolean> {
        return try {
            userDao.clearUserData()
            userPreferences.clear()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка выхода")
        }
    }
}
