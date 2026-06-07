package com.example.onlinestore.ui.screens.home.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.usecases.cart.CartUseCases
import com.example.onlinestore.domain.usecases.products.ProductUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.home.data.HomeEffect
import com.example.onlinestore.ui.screens.home.data.HomeIntent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getProducts: ProductUseCases.GetProducts,
    private val searchProducts: ProductUseCases.SearchProducts,
    private val cartUseCases: CartUseCases,
    private val toggleFavorite: ProductUseCases.ToggleFavorite
) : BaseViewModel<HomeIntent, HomeState, HomeEffect>() {

    override fun createInitialState(): HomeState = HomeState()

    override fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadInitialData -> loadInitialData()
            is HomeIntent.Retry -> loadInitialData()
            is HomeIntent.SearchQueryChanged -> updateSearchQuery(intent.query)
            is HomeIntent.ProductClicked -> navigateToProductDetail(intent.productId)
            is HomeIntent.AddToCart -> addProductToCart(intent.productId)
            is HomeIntent.ToggleFavorite -> toggleProductFavorite(intent.productId)
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            getProducts(page = 1, search = null).onSuccess { products ->
                setState {
                    copy(
                        products = products,
                        isLoading = false,
                        error = if (products.isEmpty()) "Товары не найдены" else null
                    )
                }
            }.onFailure { error ->
                setState {
                    copy(
                        error = error.message ?: "Ошибка загрузки товаров",
                        isLoading = false
                    )
                }
                setEffect { HomeEffect.ShowError("Не удалось загрузить товары") }
            }
        }
    }

    private fun updateSearchQuery(query: String) {
        setState { copy(searchQuery = query) }

        if (query.length > 2) {
            performSearch(query)
        } else if (query.isEmpty()) {
            loadInitialData()
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }

            searchProducts(query).onSuccess { products ->
                setState {
                    copy(
                        products = products,
                        isLoading = false,
                        error = if (products.isEmpty()) "По запросу \"$query\" ничего не найдено" else null
                    )
                }
            }.onFailure { error ->
                setState {
                    copy(
                        error = error.message ?: "Ошибка поиска",
                        isLoading = false
                    )
                }
                setEffect { HomeEffect.ShowError("Не удалось выполнить поиск") }
            }
        }
    }

    private fun addProductToCart(productId: String) {
        viewModelScope.launch {
            cartUseCases.addToCartById(productId, quantity = 1).onSuccess { cartItem ->
                val productName = state.value.products.find { it.id == productId }?.name ?: "Товар"
                setEffect { HomeEffect.ShowMessage("$productName добавлен в корзину") }
            }.onFailure { error ->
                setEffect { HomeEffect.ShowError("Не удалось добавить товар в корзину") }
            }
        }
    }

    private fun toggleProductFavorite(productId: String) {
        viewModelScope.launch {
            // Вызываем use case для добавления/удаления из избранного
            toggleFavorite(productId).onSuccess { isNowFavorite ->
                // Обновляем состояние товара в списке
                val updatedProducts = state.value.products.map { product ->
                    if (product.id == productId) {
                        product.copy(isFavorite = isNowFavorite)
                    } else {
                        product
                    }
                }

                setState { copy(products = updatedProducts) }

                // Показываем соответствующее сообщение
                val productName = state.value.products.find { it.id == productId }?.name ?: "Товар"
                val message = if (isNowFavorite) {
                    "$productName добавлен в избранное"
                } else {
                    "$productName удален из избранного"
                }

                setEffect { HomeEffect.ShowMessage(message) }
            }.onFailure { error ->
                setEffect { HomeEffect.ShowError("Не удалось обновить избранное") }
            }
        }
    }

    private fun navigateToProductDetail(productId: String) {
        setEffect { HomeEffect.NavigateToProductDetail(productId) }
    }
}
