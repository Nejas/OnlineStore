package com.example.onlinestore.ui.screens.orders.data
import com.example.onlinestore.ui.mvi.BaseEffect

sealed class OrdersEffect : BaseEffect {
    data class NavigateToOrderDetails(val orderId: String) : OrdersEffect()
    data class ShowError(val message: String) : OrdersEffect()
}
