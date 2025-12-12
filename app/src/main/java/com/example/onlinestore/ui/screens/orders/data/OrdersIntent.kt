package com.example.onlinestore.ui.screens.orders.data

import com.example.onlinestore.ui.mvi.BaseIntent

sealed class OrdersIntent : BaseIntent {
    data object Load : OrdersIntent()
    data object Refresh : OrdersIntent()
    data class ClickOrder(val orderId: String) : OrdersIntent()
}