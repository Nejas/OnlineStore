package com.example.onlinestore.ui.screens.home.viewmodel

import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.ui.mvi.BaseState

data class HomeState(
    val products: List<Product> = emptyList(),    // Список товаров
    val searchQuery: String = "",                 // Поисковый запрос
    val isLoading: Boolean = false,               // Загрузка
    val error: String? = null                     // Ошибка
) : BaseState {
    override fun getErrorMessage(): String? = error

    val hasProducts: Boolean get() = products.isNotEmpty()
    val showEmptyState: Boolean get() = products.isEmpty() && !isLoading && error == null
}