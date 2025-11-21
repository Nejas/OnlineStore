package com.example.onlinestore.domain.usecases.products

import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.repository.IProductRepository
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val productRepository: IProductRepository
) {
    suspend operator fun invoke(page: Int = 1, search: String? = null): Result<List<Product>> {
        return productRepository.getProducts(page, search)
    }
}