package com.example.onlinestore.domain.usecases.products

import com.example.onlinestore.domain.models.Category
import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.repository.IProductRepository
import javax.inject.Inject

class ProductUseCases @Inject constructor(
    val repository: IProductRepository
) {
    // GetProducts UseCase
    class GetProducts @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(page: Int = 1, search: String? = null): Result<List<Product>> {
            return repository.getProducts(page, search)
        }
    }

    // GetCategories UseCase
    class GetCategories @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(): Result<List<Category>> {
            return repository.getCategories()
        }
    }

    // GetProductDetail UseCase
    class GetProductDetail @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(productId: String): Result<Product> {
            return repository.getProductDetail(productId)
        }
    }

    // SearchProducts UseCase
    class SearchProducts @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(query: String): Result<List<Product>> {
            return repository.searchProducts(query)
        }
    }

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
}