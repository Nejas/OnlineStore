package com.example.onlinestore.ui.screens.cart.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.usecases.cart.CartUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.cart.data.CartState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartUseCases: CartUseCases
) : BaseViewModel<CartIntent, CartState, CartEffect>() {

    // Потоки для наблюдения за корзиной
    private val cartItemsFlow = cartUseCases.repository.observeCartItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val cartTotalFlow = cartUseCases.repository.observeCartTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val cartItemsCountFlow = cartUseCases.repository.observeCartItemsCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    init {
        // Начинаем наблюдение за изменениями корзины
        observeCartChanges()
        // Загружаем корзину при создании
        processIntent(CartIntent.LoadCart)
    }

    override fun createInitialState(): CartState = CartState.Loading

    override fun handleIntent(intent: CartIntent) {
        when (intent) {
            is CartIntent.LoadCart -> loadCart()
            is CartIntent.AddToCart -> addToCart(intent.productId, intent.variantId, intent.quantity)
            is CartIntent.UpdateQuantity -> updateQuantity(intent.cartItemId, intent.quantity)
            is CartIntent.RemoveItem -> removeItem(intent.cartItemId)
            is CartIntent.ClearCart -> clearCart()
            is CartIntent.IncrementQuantity -> incrementQuantity(intent.cartItemId)
            is CartIntent.DecrementQuantity -> decrementQuantity(intent.cartItemId)
            is CartIntent.NavigateToCheckout -> navigateToCheckout()
            is CartIntent.NavigateBack -> navigateBack()
        }
    }

    private fun loadCart() {
        viewModelScope.launch {
            setState { CartState.Loading }

            cartUseCases.getCartItems().onSuccess { items ->
                if (items.isEmpty()) {
                    setState { CartState.Empty }
                } else {
                    setState {
                        CartState.Content(
                            items = items,
                            totalPrice = items.sumOf { it.totalPrice },
                            totalItems = items.sumOf { it.quantity }
                        )
                    }
                }
            }.onFailure { error ->
                setState { CartState.Error(error.message ?: "Ошибка загрузки корзины") }
                setEffect { CartEffect.ShowError("Не удалось загрузить корзину") }
            }
        }
    }

    private fun addToCart(productId: String, variantId: String?, quantity: Int) {
        viewModelScope.launch {
            cartUseCases.addToCartById(productId, variantId, quantity)
                .onSuccess {
                    setEffect { CartEffect.ShowMessage("Товар добавлен в корзину") }
                }
                .onFailure { error ->
                    setEffect { CartEffect.ShowError("Ошибка: ${error.message}") }
                }
        }
    }

    private fun updateQuantity(cartItemId: String, quantity: Int) {
        viewModelScope.launch {
            if (quantity <= 0) {
                removeItem(cartItemId)
                return@launch
            }

            cartUseCases.updateCartItem(cartItemId, quantity)
                .onSuccess {
                    setEffect { CartEffect.ShowMessage("Количество обновлено") }
                }
                .onFailure { error ->
                    setEffect { CartEffect.ShowError("Ошибка обновления: ${error.message}") }
                }
        }
    }

    private fun removeItem(cartItemId: String) {
        viewModelScope.launch {
            cartUseCases.removeFromCart(cartItemId)
                .onSuccess {
                    setEffect { CartEffect.ShowMessage("Товар удален из корзины") }
                }
                .onFailure { error ->
                    setEffect { CartEffect.ShowError("Ошибка удаления: ${error.message}") }
                }
        }
    }

    private fun clearCart() {
        viewModelScope.launch {
            cartUseCases.clearCart()
                .onSuccess {
                    setEffect { CartEffect.ShowMessage("Корзина очищена") }
                    setState { CartState.Empty }
                }
                .onFailure { error ->
                    setEffect { CartEffect.ShowError("Ошибка очистки: ${error.message}") }
                }
        }
    }

    private fun incrementQuantity(cartItemId: String) {
        viewModelScope.launch {
            val currentItem = cartItemsFlow.value.find { it.id == cartItemId }
            currentItem?.let {
                updateQuantity(cartItemId, it.quantity + 1)
            }
        }
    }

    private fun decrementQuantity(cartItemId: String) {
        viewModelScope.launch {
            val currentItem = cartItemsFlow.value.find { it.id == cartItemId }
            currentItem?.let {
                updateQuantity(cartItemId, it.quantity - 1)
            }
        }
    }

    private fun navigateToCheckout() {
        setEffect { CartEffect.NavigateToCheckout }
    }

    private fun navigateBack() {
        setEffect { CartEffect.NavigateBack }
    }

    // Наблюдение за изменениями корзины в реальном времени
    private fun observeCartChanges() {
        viewModelScope.launch {
            combine(
                cartItemsFlow,
                cartTotalFlow,
                cartItemsCountFlow
            ) { items, total, count ->
                Triple(items, total, count)
            }.collect { (items, total, count) ->
                when (val currentState = state.value) {
                    is CartState.Content -> {
                        setState {
                            CartState.Content(
                                items = items,
                                totalPrice = total,
                                totalItems = count
                            )
                        }
                    }
                    is CartState.Empty -> {
                        if (items.isNotEmpty()) {
                            setState {
                                CartState.Content(
                                    items = items,
                                    totalPrice = total,
                                    totalItems = count
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    // Вспомогательные методы для UI
    fun getFormattedTotal(): String {
        val total = cartTotalFlow.value
        return "%.2f ₽".format(total)
    }

    fun getFormattedItemsCount(): String {
        val count = cartItemsCountFlow.value
        return when {
            count % 10 == 1 && count % 100 != 11 -> "$count товар"
            count % 10 in 2..4 && count % 100 !in 12..14 -> "$count товара"
            else -> "$count товаров"
        }
    }
}