package com.example.onlinestore.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val middleName: String?,
    val phone: String?,
    val role: String,
    val isActive: Boolean,
    val createdAt: Long?
)