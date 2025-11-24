// 📁 data/repository/ProductRepository.kt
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
            println("🔄 Repository: Getting products, page=$page, search=$search")
            val response = apiService.getProducts(page, search)

            if (response.isSuccessful) {
                val body = response.body()
                println("✅ Repository: Response successful, products count=${body?.products?.size}")

                val products = body?.products?.map { it.toDomain() } ?: emptyList()
                println("📊 Repository: Mapped ${products.size} products")

                // Сохраняем в кэш если есть продукты
                if (products.isNotEmpty()) {
                    productDao.insertAll(products.map { it.toEntity() })
                }

                Result.success(products)
            } else {
                println("❌ Repository: Response not successful, code=${response.code()}, message=${response.message()}")
                // Пробуем получить из кэша
                val cached = productDao.getAll().map { it.toDomain() }
                if (cached.isNotEmpty()) {
                    println("💾 Repository: Using cached data, ${cached.size} products")
                    Result.success(cached)
                } else {
                    val errorMsg = "Network error: ${response.code()} ${response.message()}"
                    println("❌ Repository: $errorMsg")
                    Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: Exception) {
            println("❌ Repository: Exception: ${e.message}")
            // Fallback to cache
            val cached = productDao.getAll().map { it.toDomain() }
            if (cached.isNotEmpty()) {
                println("💾 Repository: Fallback to cache, ${cached.size} products")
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
                    Result.success(body.toDomain())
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