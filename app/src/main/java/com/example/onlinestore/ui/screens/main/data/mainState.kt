package com.example.onlinestore.ui.screens.main.data

import com.example.onlinestore.domain.models.Category
import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.ui.mvi.BaseState

data class MainState(
    // Данные
    val featuredProducts: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val popularProducts: List<Product> = emptyList(),

    // Состояние UI
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",

    // Сессии/кэш
    val favoriteProductIds: Set<String> = emptySet(),
    val cartItemsCount: Int = 0
) : BaseState {

    override fun getErrorMessage(): String? = error

    // Вычисляемые свойства
    val hasData: Boolean
        get() = featuredProducts.isNotEmpty() || categories.isNotEmpty()

    val showEmptyState: Boolean
        get() = !isLoading && !hasData && error == null

    val showSearchResults: Boolean
        get() = searchQuery.isNotBlank()

    // Вспомогательные методы
    fun isProductFavorite(productId: String): Boolean = favoriteProductIds.contains(productId)

    fun getFilteredProducts(): List<Product> {
        if (searchQuery.isBlank()) return featuredProducts
        return featuredProducts.filter { product ->
            product.name.contains(searchQuery, ignoreCase = true) ||
                    product.description.contains(searchQuery, ignoreCase = true) ||
                    product.category.contains(searchQuery, ignoreCase = true)
        }
    }
}