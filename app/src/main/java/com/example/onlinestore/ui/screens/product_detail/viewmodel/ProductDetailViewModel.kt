package com.example.onlinestore.ui.screens.product_detail.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.usecases.cart.CartUseCases
import com.example.onlinestore.domain.usecases.products.ProductUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.product_detail.data.ProductDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val getProductDetail: ProductUseCases.GetProductDetail,
    private val toggleFavorite: ProductUseCases.ToggleFavorite,
    private val cartUseCases: CartUseCases,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<ProductDetailIntent, ProductDetailState, ProductDetailEffect>() {

    private val productId: String = checkNotNull(savedStateHandle["productId"]) {
        "productId parameter is required"
    }

    init {
        // Автоматически загружаем товар при создании ViewModel
        handleIntent(ProductDetailIntent.LoadProduct)
    }

    override fun createInitialState(): ProductDetailState = ProductDetailState()

    override fun handleIntent(intent: ProductDetailIntent) {
        when (intent) {
            ProductDetailIntent.LoadProduct -> loadProduct()
            ProductDetailIntent.Retry -> loadProduct()
            ProductDetailIntent.AddToCart -> addToCart()
            ProductDetailIntent.ToggleFavorite -> toggleProductFavorite()
            is ProductDetailIntent.SelectVariant -> selectVariant(intent.variantIndex)
            is ProductDetailIntent.SelectColor -> selectColor(intent.color)
            is ProductDetailIntent.SelectSize -> selectSize(intent.size)
            is ProductDetailIntent.ChangeQuantity -> changeQuantity(intent.quantity)
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            getProductDetail(productId).onSuccess { product ->
                // Автоматически выбираем первый доступный вариант
                val selectedVariantIndex = if (product.variants.isNotEmpty()) 0 else 0
                val selectedColor = product.variants.firstOrNull()?.color
                val selectedSize = product.variants.firstOrNull()?.size

                setState {
                    copy(
                        product = product,
                        selectedVariantIndex = selectedVariantIndex,
                        selectedColor = selectedColor,
                        selectedSize = selectedSize,
                        isLoading = false
                    )
                }
            }.onFailure { error ->
                setState {
                    copy(
                        error = error.message ?: "Не удалось загрузить товар",
                        isLoading = false
                    )
                }
                setEffect { ProductDetailEffect.ShowError("Ошибка загрузки товара") }
            }
        }
    }

    private fun addToCart() {
        viewModelScope.launch {
            val currentState = state.value
            val product = currentState.product ?: return@launch

            setState { copy(isLoading = true) }

            cartUseCases.addProductToCart(
                product = product,
                selectedVariantIndex = currentState.selectedVariantIndex,
                quantity = currentState.quantity
            ).onSuccess { cartItem ->
                setState { copy(isLoading = false) }
                setEffect {
                    ProductDetailEffect.ShowMessage("${product.name} добавлен в корзину")
                }
            }.onFailure { error ->
                setState { copy(isLoading = false) }

                // Более детальная обработка ошибок
                val errorMessage = when {
                    error.message?.contains("необходимо выбрать вариацию") == true -> {
                        "Пожалуйста, выберите размер и цвет"
                    }
                    error.message?.contains("нет в наличии") == true -> {
                        "Этот вариант товара закончился"
                    }
                    else -> {
                        "Не удалось добавить в корзину"
                    }
                }

                setEffect { ProductDetailEffect.ShowError(errorMessage) }
            }
        }
    }

    private fun toggleProductFavorite() {
        viewModelScope.launch {
            val currentProduct = state.value.product ?: return@launch

            toggleFavorite(productId).onSuccess { isNowFavorite ->
                // Обновляем состояние продукта
                val updatedProduct = currentProduct.copy(isFavorite = isNowFavorite)

                setState {
                    copy(product = updatedProduct)
                }

                // Показываем сообщение
                val message = if (isNowFavorite) {
                    "${currentProduct.name} добавлен в избранное"
                } else {
                    "${currentProduct.name} удален из избранного"
                }

                setEffect { ProductDetailEffect.ShowMessage(message) }
            }.onFailure { error ->
                setEffect { ProductDetailEffect.ShowError("Не удалось обновить избранное") }
            }
        }
    }

    private fun selectVariant(variantIndex: Int) {
        val product = state.value.product ?: return
        if (variantIndex in product.variants.indices) {
            val variant = product.variants[variantIndex]
            setState {
                copy(
                    selectedVariantIndex = variantIndex,
                    selectedColor = variant.color,
                    selectedSize = variant.size
                )
            }
        }
    }

    private fun selectColor(color: String) {
        val product = state.value.product ?: return

        // Находим первый вариант с указанным цветом
        val variantIndex = product.variants.indexOfFirst { it.color == color }
        if (variantIndex != -1) {
            setState {
                copy(
                    selectedVariantIndex = variantIndex,
                    selectedColor = color,
                    selectedSize = product.variants[variantIndex].size
                )
            }
        }
    }

    private fun selectSize(size: String) {
        val product = state.value.product ?: return

        // Находим первый вариант с указанным размером
        val variantIndex = product.variants.indexOfFirst { it.size == size }
        if (variantIndex != -1) {
            setState {
                copy(
                    selectedVariantIndex = variantIndex,
                    selectedSize = size,
                    selectedColor = product.variants[variantIndex].color
                )
            }
        }
    }

    private fun changeQuantity(quantity: Int) {
        if (quantity > 0 && quantity <= 99) {
            setState { copy(quantity = quantity) }
        }
    }
}