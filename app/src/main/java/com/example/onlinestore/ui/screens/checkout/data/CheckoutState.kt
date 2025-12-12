package com.example.onlinestore.ui.screens.checkout.data

import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.domain.models.PaymentMethod
import com.example.onlinestore.domain.models.UserAddress
import com.example.onlinestore.ui.mvi.BaseState

sealed class CheckoutState : BaseState {
    data object Loading : CheckoutState() {
        override fun getErrorMessage(): String? = null
    }

    data object Empty : CheckoutState() {
        override fun getErrorMessage(): String? = null
    }

    data class Error(val message: String) : CheckoutState() {
        override fun getErrorMessage(): String? = message
    }

    data class Content(
        val cartItems: List<CartItem> = emptyList(),
        val userAddresses: List<UserAddress> = emptyList(),
        val paymentMethods: List<PaymentMethod> = emptyList(),
        val selectedShippingAddressId: String? = null,
        val selectedPaymentMethodId: String? = null,
        val customerNote: String = "",
        val acceptedTerms: Boolean = false,
        val itemsTotal: Double = 0.0,
        val shippingCost: Double = 0.0,
        val discount: Double = 0.0,
        val totalAmount: Double = 0.0,
        val isCreatingOrder: Boolean = false,
        private val contentError: String? = null
    ) : CheckoutState() {
        override fun getErrorMessage(): String? = contentError


        val isFormValid: Boolean
            get() = cartItems.isNotEmpty() &&
                    selectedShippingAddressId != null &&
                    selectedPaymentMethodId != null &&
                    acceptedTerms
    }
}