package com.example.onlinestore.ui.screens.checkout.data

import com.example.onlinestore.ui.mvi.BaseEffect

sealed class CheckoutEffect : BaseEffect {
    data object NavigateBack : CheckoutEffect()
    data class OrderCreated(val orderId: String) : CheckoutEffect()
    data class ShowMessage(val message: String) : CheckoutEffect()
    data class ShowError(val message: String) : CheckoutEffect()
}