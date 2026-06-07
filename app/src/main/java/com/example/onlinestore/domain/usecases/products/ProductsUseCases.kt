package com.example.onlinestore.domain.usecases.products

import com.example.onlinestore.domain.models.Category
import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.repository.IProductRepository
import javax.inject.Inject

object ProductUseCases {
    class GetProducts @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(page: Int = 1, search: String? = null): Result<List<Product>> {
            return repository.getProducts(page, search)
        }
    }

    class GetCategories @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(): Result<List<Category>> {
            return repository.getCategories()
        }
    }

    class GetProductDetail @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(productId: String): Result<Product> {
            return repository.getProductDetail(productId)
        }
    }

    class SearchProducts @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(query: String): Result<List<Product>> {
            return repository.searchProducts(query)
        }
    }

    class ToggleFavorite @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(productId: String): Result<Boolean> {
            return repository.toggleFavorite(productId)
        }
    }

    class GetFavorites @Inject constructor(
        private val repository: IProductRepository
    ) {
        suspend operator fun invoke(): Result<List<Product>> {
            return repository.getFavorites()
        }
    }
}
