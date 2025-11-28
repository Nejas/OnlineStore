// 📁 domain/repository/IUserRepository.kt
package com.example.onlinestore.domain.repository

import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.models.Resource

interface IUserRepository {
    suspend fun getUserProfile(userId: String): Resource<User>
    suspend fun updateUserProfile(userId: String, firstName: String, lastName: String, phone: String?): Resource<User>
    suspend fun logout(): Resource<Boolean>
}