package com.example.onlinestore.domain.models
data class Category(
    val id: String,
    val name: String,
    val description: String? = null,
    val imageUrl: String? = null,
    val parentId: String? = null,
    val parentName: String? = null,
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)