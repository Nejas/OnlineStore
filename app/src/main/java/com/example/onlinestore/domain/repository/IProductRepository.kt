package com.example.onlinestore.domain.repository

import com.example.onlinestore.domain.models.Brand
import com.example.onlinestore.domain.models.Category
import com.example.onlinestore.domain.models.Product
import kotlin.Result

interface IProductRepository {
    suspend fun getProducts(page: Int = 1, search: String? = null): Result<List<Product>>
    suspend fun getProductDetail(productId: String): Result<Product>
    suspend fun getCategories(): Result<List<Category>>
    suspend fun getBrands(): Result<List<Brand>>
    suspend fun searchProducts(query: String): Result<List<Product>>
    suspend fun getProductsByCategory(categoryId: String): Result<List<Product>>
    suspend fun toggleFavorite(productId: String): Result<Boolean>
    suspend fun getFavorites(): Result<List<Product>>
    suspend fun isFavorite(productId: String): Result<Boolean>

}