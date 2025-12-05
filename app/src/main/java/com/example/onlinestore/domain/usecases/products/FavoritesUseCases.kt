package com.example.onlinestore.domain.usecases.products

import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.repository.IProductRepository
import javax.inject.Inject

class FavoritesUseCases @Inject constructor(
    val repository: IProductRepository
) {
    // ToggleFavorite UseCase
    class ToggleFavorite @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(productId: String): Result<Boolean> {
            return repository.toggleFavorite(productId)
        }
    }

    // GetFavorites UseCase
    class GetFavorites @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(): Result<List<Product>> {
            return repository.getFavorites()
        }
    }

    // CheckIsFavorite UseCase
    class CheckIsFavorite @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(productId: String): Result<Boolean> {
            // В твоем репозитории нет такого метода, добавим
            return try {
                // Ты можешь добавить отдельный метод в репозитории
                // или использовать существующий через адаптер
                val favorites = repository.getFavorites()
                favorites.map { favoritesList ->
                    favoritesList.any { it.id == productId }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}