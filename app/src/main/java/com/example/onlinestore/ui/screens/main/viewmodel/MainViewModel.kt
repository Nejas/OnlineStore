package com.example.onlinestore.ui.screens.main.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.usecases.products.ProductUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.main.data.MainState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getProducts: ProductUseCases.GetProducts,
    private val getCategories: ProductUseCases.GetCategories,
    private val toggleFavorite: ProductUseCases.ToggleFavorite
) : BaseViewModel<MainIntent, MainState, MainEffect>() {

    override fun createInitialState(): MainState = MainState()

    override fun handleIntent(intent: MainIntent) {
        when (intent) {
            // Загрузка данных
            is MainIntent.LoadInitialData -> loadInitialData()
            is MainIntent.Retry -> loadInitialData()

            // Поиск
            is MainIntent.SearchQueryChanged -> updateSearchQuery(intent.query)
            is MainIntent.SearchClicked -> navigateToSearch()
            is MainIntent.ClearSearch -> clearSearch()

            // Навигация
            is MainIntent.ProductClicked -> navigateToProductDetail(intent.productId)
            is MainIntent.CategoryClicked -> navigateToCategory(intent.categoryId)
            is MainIntent.SeeAllProductsClicked -> navigateToAllProducts()
            is MainIntent.OpenCartClicked -> navigateToCart()
            is MainIntent.OpenProfileClicked -> navigateToProfile()

            // Действия
            is MainIntent.ToggleFavorite -> toggleProductFavorite(intent.productId)
            is MainIntent.AddToCart -> addProductToCart(intent.productId, intent.variantId)
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            // Параллельная загрузка товаров и категорий
            val productsDeferred = launch { loadFeaturedProducts() }
            val categoriesDeferred = launch { loadCategories() }

            // Ждем завершения обеих загрузок
            productsDeferred.join()
            categoriesDeferred.join()

            setState { copy(isLoading = false) }
        }
    }

    private suspend fun loadFeaturedProducts() {
        getProducts(page = 1, search = null).onSuccess { products ->
            setState {
                copy(
                    featuredProducts = products.take(6),
                    popularProducts = products.sortedByDescending { it.id }.take(4)
                )
            }
        }.onFailure { error ->
            setState { copy(error = error.message ?: "Ошибка загрузки товаров") }
            setEffect { MainEffect.ShowError("Не удалось загрузить товары") }
        }
    }

    private suspend fun loadCategories() {
        getCategories().onSuccess { categories ->
            setState { copy(categories = categories.take(8)) }
        }.onFailure { error ->
            setState { copy(error = error.message ?: "Ошибка загрузки категорий") }
            setEffect { MainEffect.ShowError("Не удалось загрузить категории") }
        }
    }

    private fun updateSearchQuery(query: String) {
        setState { copy(searchQuery = query) }

        // Автопоиск при вводе (опционально)
        if (query.length > 2) {
            performSearch(query)
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            // Можно добавить debounce здесь
            getProducts(search = query).onSuccess { products ->
                setState { copy(featuredProducts = products) }
            }
        }
    }

    private fun clearSearch() {
        setState { copy(searchQuery = "") }
        loadInitialData() // Возвращаем исходные данные
    }

    private fun toggleProductFavorite(productId: String) {
        viewModelScope.launch {
            toggleFavorite(productId).onSuccess { isFavorite ->
                val newFavorites = if (isFavorite) {
                    state.value.favoriteProductIds + productId
                } else {
                    state.value.favoriteProductIds - productId
                }

                setState { copy(favoriteProductIds = newFavorites) }
                setEffect {
                    MainEffect.ToggleFavoriteSuccess(isFavorite)
                }
            }.onFailure { error ->
                setEffect {
                    MainEffect.ShowError("Не удалось обновить избранное")
                }
            }
        }
    }

    private fun addProductToCart(productId: String, variantId: String?) {
        viewModelScope.launch {
            // Здесь будет логика добавления в корзину
            val product = state.value.featuredProducts.find { it.id == productId }
            setEffect {
                MainEffect.AddToCartSuccess(product?.name ?: "Товар")
            }

            // Обновляем счетчик корзины
            setState { copy(cartItemsCount = state.value.cartItemsCount + 1) }
        }
    }

    // Навигационные методы
    private fun navigateToProductDetail(productId: String) {
        setEffect { MainEffect.NavigateToProductDetail(productId) }
    }

    private fun navigateToCategory(categoryId: String) {
        setEffect { MainEffect.NavigateToCategory(categoryId) }
    }

    private fun navigateToSearch() {
        setEffect { MainEffect.NavigateToSearch }
    }

    private fun navigateToAllProducts() {
        setEffect { MainEffect.NavigateToAllProducts }
    }

    private fun navigateToCart() {
        setEffect { MainEffect.NavigateToCart }
    }

    private fun navigateToProfile() {
        setEffect { MainEffect.NavigateToProfile }
    }
}