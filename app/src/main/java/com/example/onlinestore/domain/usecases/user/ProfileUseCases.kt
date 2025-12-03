package com.example.onlinestore.domain.usecases.user

import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.repository.IUserRepository
import javax.inject.Inject

class ProfileUseCases @Inject constructor(
    private val repository: IUserRepository
) {
    suspend fun getUserProfile(userId: String): Resource<User> {
        val result = repository.getUserProfile(userId)
        return result
    }

    suspend fun updateUserProfile(
        userId: String,
        firstName: String,
        lastName: String,
        phone: String?
    ): Resource<User> {
        return repository.updateUserProfile(userId, firstName, lastName, phone)
    }

    suspend fun logout(): Resource<Boolean> {
        return repository.logout()
    }
}