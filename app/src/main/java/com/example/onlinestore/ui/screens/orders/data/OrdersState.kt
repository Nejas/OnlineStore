package com.example.onlinestore.ui.screens.orders.data

import com.example.onlinestore.domain.models.Order
import com.example.onlinestore.ui.mvi.BaseState

data class OrdersState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val orders: List<Order> = emptyList(),
    val message: String? = null
) : BaseState {

    override fun getErrorMessage(): String? = message
}
