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

                // Используем маппер из DTO в Domain
                val products = body?.products?.map { it.toDomain() } ?: emptyList()

                // Получаем избранные ID
                val favoriteIds = favoritesDao.getAllFavorites()
                    .map { it.productId }
                    .toSet()

                // Добавляем информацию об избранном
                val productsWithFavorites = products.map { product ->
                    product.copy(isFavorite = product.id in favoriteIds)
                }

                // Сохраняем в базу
                if (products.isNotEmpty()) {
                    productDao.insertAll(products.map { it.toEntity() })
                }

                Result.success(productsWithFavorites)
            } else {
                // Загружаем из кэша с информацией об избранном
                loadProductsFromCache()
            }
        } catch (e: Exception) {
            // При ошибке тоже загружаем из кэша
            loadProductsFromCache()
        }
    }
    private suspend fun loadProductsFromCache(): Result<List<Product>> {
        return try {
            val cachedProducts = productDao.getAll()
            val favoriteIds = favoritesDao.getAllFavorites()
                .map { it.productId }
                .toSet()

            val cachedWithFavorites = cachedProducts.map { entity ->
                entity.toDomain(isFavorite = entity.id in favoriteIds)
            }

            if (cachedWithFavorites.isNotEmpty()) {
                Result.success(cachedWithFavorites)
            } else {
                Result.failure(Exception("No cached data available"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProductDetail(productId: String): Result<Product> {
        return try {
            val response = apiService.getProductDetail(productId)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    // Используем маппер
                    val product = body.product.toDomain()

                    // Проверяем избранное
                    val isFavorite = favoritesDao.isFavorite(productId)

                    Result.success(product.copy(isFavorite = isFavorite))
                } else {
                    Result.failure(Exception("Product not found in response"))
                }
            } else {
                // Проверяем в локальной БД
                loadProductFromCache(productId)
            }
        } catch (e: Exception) {
            loadProductFromCache(productId)
        }
    }

    private suspend fun loadProductFromCache(productId: String): Result<Product> {
        return try {
            val entity = productDao.getById(productId)
            if (entity != null) {
                val isFavorite = favoritesDao.isFavorite(productId)
                Result.success(entity.toDomain(isFavorite = isFavorite))
            } else {
                Result.failure(Exception("Product not found in cache"))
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
                // Удаляем из избранного
                favoritesDao.removeFavorite(productId)
                Result.success(false)
            } else {
                // Добавляем в избранное
                favoritesDao.addFavorite(
                    FavoriteEntity(
                        productId = productId,
                        addedAt = System.currentTimeMillis()
                    )
                )
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFavorites(): Result<List<Product>> {
        return try {
            // Получаем ID избранных товаров
            val favorites = favoritesDao.getAllFavorites()
            if (favorites.isEmpty()) {
                return Result.success(emptyList())
            }

            val favoriteIds = favorites.map { it.productId }

            // Получаем продукты из базы
            val productsFromDb = productDao.getByIds(favoriteIds)

            // Сортируем по дате добавления в избранное
            val favoritesMap = favorites.associateBy { it.productId }

            val sortedProducts = productsFromDb.map { entity ->
                val addedAt = favoritesMap[entity.id]?.addedAt ?: 0
                entity to addedAt
            }.sortedByDescending { (_, addedAt) -> addedAt }
                .map { (entity, _) ->
                    entity.toDomain(isFavorite = true) // Все эти товары точно в избранном
                }

            Result.success(sortedProducts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Добавим метод для проверки избранного
    override suspend fun isFavorite(productId: String): Result<Boolean> {
        return try {
            val isFavorite = favoritesDao.isFavorite(productId)
            Result.success(isFavorite)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}