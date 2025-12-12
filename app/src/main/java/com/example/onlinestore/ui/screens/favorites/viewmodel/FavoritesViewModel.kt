package com.example.onlinestore.ui.screens.favorites.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.usecases.products.ProductUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.favorites.data.FavoritesEffect
import com.example.onlinestore.ui.screens.favorites.data.FavoritesIntent
import com.example.onlinestore.ui.screens.favorites.data.FavoritesState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavorites: ProductUseCases.GetFavorites,
    private val toggleFavoriteUseCases: ProductUseCases.ToggleFavorite
) : BaseViewModel<FavoritesIntent, FavoritesState, FavoritesEffect>() {

    override fun createInitialState(): FavoritesState = FavoritesState()

    override fun handleIntent(intent: FavoritesIntent) {
        when (intent) {
            FavoritesIntent.LoadFavorites -> loadFavorites()
            is FavoritesIntent.ToggleFavorite -> toggleFavorite(intent.productId)
            is FavoritesIntent.ProductClicked -> navigateToProduct(intent.productId)
            FavoritesIntent.Retry -> loadFavorites()
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            getFavorites().onSuccess { favorites ->
                setState {
                    copy(
                        favorites = favorites,
                        isLoading = false,
                        error = if (favorites.isEmpty()) "В избранном пока ничего нет" else null
                    )
                }
            }.onFailure { error ->
                setState {
                    copy(
                        error = error.message ?: "Ошибка загрузки избранного",
                        isLoading = false
                    )
                }
                setEffect { FavoritesEffect.ShowError("Не удалось загрузить избранное") }
            }
        }
    }

    private fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCases(productId).onSuccess { isNowFavorite ->
                if (!isNowFavorite) {
                    // Товар удален из избранного - убираем из списка
                    val updatedFavorites = state.value.favorites.filter { it.id != productId }
                    setState {
                        copy(
                            favorites = updatedFavorites,
                            error = if (updatedFavorites.isEmpty()) "В избранном пока ничего нет" else null
                        )
                    }
                    setEffect { FavoritesEffect.ShowMessage("Товар удален из избранного") }
                } else {
                    // Товар добавлен в избранное - перезагружаем список
                    loadFavorites()
                    setEffect { FavoritesEffect.ShowMessage("Товар добавлен в избранное") }
                }
            }.onFailure { error ->
                setEffect { FavoritesEffect.ShowError("Не удалось обновить избранное") }
            }
        }
    }

    private fun navigateToProduct(productId: String) {
        setEffect { FavoritesEffect.NavigateToProductDetail(productId) }
    }
}