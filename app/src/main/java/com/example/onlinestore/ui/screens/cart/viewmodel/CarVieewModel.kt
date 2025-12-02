/*
package com.example.onlinestore.presentation.screens.cart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.usecases.cart.*
import com.example.onlinestore.ui.screens.cart.data.CartState
import com.example.onlinestore.ui.screens.cart.viewmodel.CartIntent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val getCartItemsUseCase: GetCartItemsUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val updateCartItemUseCase: UpdateCartItemUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
    private val getCartTotalUseCase: GetCartTotalUseCase,
    private val getCartItemsCountUseCase: GetCartItemsCountUseCase,
    private val clearCartUseCase: ClearCartUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CartState())
    val state: StateFlow<CartState> = _state.asStateFlow()

    init {
        loadCartItems()
    }

    fun onEvent(event: CartIntent) {
        when (event) {
            CartIntent.LoadCartItems -> loadCartItems()
            is CartIntent.AddToCart -> addToCart(event.productId, event.variantId, event.quantity)
            is CartIntent.UpdateQuantity -> updateQuantity(event.cartItemId, event.quantity)
            is CartIntent.RemoveFromCart -> removeFromCart(event.cartItemId)
            CartIntent.ClearCart -> clearCart()
        }
    }

    private fun loadCartItems() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val itemsResult = getCartItemsUseCase()
            val totalResult = getCartTotalUseCase()
            val countResult = getCartItemsCountUseCase()

            _state.value = _state.value.copy(
                isLoading = false,
                cartItems = itemsResult.getOrElse { emptyList() },
                totalAmount = totalResult.getOrElse { 0.0 },
                itemsCount = countResult.getOrElse { 0 },
                error = itemsResult.exceptionOrNull()?.message
            )
        }
    }

    private fun addToCart(productId: String, variantId: String?, quantity: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = addToCartUseCase(productId, variantId, quantity)
            if (result.isSuccess) {
                loadCartItems()
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    private fun updateQuantity(cartItemId: String, quantity: Int) {
        viewModelScope.launch {
            val result = updateCartItemUseCase(cartItemId, quantity)
            if (result.isSuccess) {
                loadCartItems()
            } else {
                _state.value = _state.value.copy(
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    private fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            val result = removeFromCartUseCase(cartItemId)
            if (result.isSuccess) {
                loadCartItems()
            } else {
                _state.value = _state.value.copy(
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    private fun clearCart() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = clearCartUseCase()
            if (result.isSuccess) {
                loadCartItems()
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }
}*/
