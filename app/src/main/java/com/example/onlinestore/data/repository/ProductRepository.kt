package com.example.onlinestore.data.repository

import com.example.onlinestore.data.local.database.dao.FavoritesDao
import com.example.onlinestore.data.local.database.dao.ProductDao
import com.example.onlinestore.data.local.database.entities.FavoriteEntity
import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.domain.models.Brand
import com.example.onlinestore.domain.models.Category
import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.repository.IProductRepository
import kotlin.Result
import javax.inject.Inject

class ProductRepository @Inject constructor(
    private val apiService: StoreApiService,
    private val productDao: ProductDao,
    private val favoritesDao: FavoritesDao
) : IProductRepository {

    override suspend fun getProducts(page: Int, search: String?): Result<List<Product>> {
        return try {
            val response = apiService.getProducts(page, search)

            if (response.isSuccessful) {
                val body = response.body()

                val products = body?.products?.map { it.toDomain() } ?: emptyList()

                if (products.isNotEmpty()) {
                    productDao.insertAll(products.map { it.toEntity() })
                }

                Result.success(products)
            } else {
                val cached = productDao.getAll().map { it.toDomain() }
                if (cached.isNotEmpty()) {
                    Result.success(cached)
                } else {
                    val errorMsg = "Network error: ${response.code()} ${response.message()}"
                    Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: Exception) {
            val cached = productDao.getAll().map { it.toDomain() }
            if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun getProductDetail(productId: String): Result<Product> {
        return try {
            val response = apiService.getProductDetail(productId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body.product.toDomain())
                } else {
                    Result.failure(Exception("Product not found in response"))
                }
            } else {
                Result.failure(Exception("Product not found: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCategories(): Result<List<Category>> {
        return try {
            val response = apiService.getCategories()
            if (response.isSuccessful && response.body()?.success == true) {
                val categories = response.body()!!.data!!.map { it.toDomain() }
                Result.success(categories)
            } else {
                Result.failure(Exception(response.body()?.error ?: "Network error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getBrands(): Result<List<Brand>> {
        return try {
            val response = apiService.getBrands()
            if (response.isSuccessful && response.body()?.success == true) {
                val brands = response.body()!!.data!!.map { it.toDomain() }
                Result.success(brands)
            } else {
                Result.failure(Exception(response.body()?.error ?: "Network error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchProducts(query: String): Result<List<Product>> {
        return getProducts(search = query)
    }

    override suspend fun getProductsByCategory(categoryId: String): Result<List<Product>> {
        return getProducts()
    }

    override suspend fun toggleFavorite(productId: String): Result<Boolean> {
        return try {
            val isCurrentlyFavorite = favoritesDao.isFavorite(productId)
            if (isCurrentlyFavorite) {
                favoritesDao.removeFavorite(productId)
                Result.success(false)
            } else {
                favoritesDao.addFavorite(FavoriteEntity(productId = productId))
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFavorites(): Result<List<Product>> {
        return try {
            val favoriteIds = favoritesDao.getAllFavorites().map { it.productId }
            val products = productDao.getByIds(favoriteIds).map { it.toDomain() }
            Result.success(products)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}