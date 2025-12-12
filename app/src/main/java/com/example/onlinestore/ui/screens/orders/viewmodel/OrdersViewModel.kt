package com.example.onlinestore.ui.screens.orders.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.usecases.order.OrderUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.orders.data.OrdersEffect
import com.example.onlinestore.ui.screens.orders.data.OrdersIntent
import com.example.onlinestore.ui.screens.orders.data.OrdersState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val orderUseCases: OrderUseCases
) : BaseViewModel<OrdersIntent, OrdersState, OrdersEffect>() {

    override fun createInitialState(): OrdersState = OrdersState(isLoading = true)

    override fun handleIntent(intent: OrdersIntent) {
        when (intent) {
            OrdersIntent.Load -> loadOrders(initial = true)
            OrdersIntent.Refresh -> loadOrders(initial = false)
            is OrdersIntent.ClickOrder -> {
                setEffect { OrdersEffect.NavigateToOrderDetails(intent.orderId) }
            }
        }
    }

    private fun loadOrders(initial: Boolean) {
        viewModelScope.launch {
            setState {
                copy(
                    isLoading = initial,
                    isRefreshing = !initial,
                    message = null
                )
            }
            val result = orderUseCases.getMyOrders()
            println("getMyOrders result: $result")
            when (result) {
                is Resource.Success -> {
                    val orders = result.data.orEmpty()
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            orders = orders,
                            message = null
                        )
                    }
                }
                is Resource.Error -> {
                    val msg = result.message ?: "Ошибка загрузки заказов"
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            message = msg
                        )
                    }
                    setEffect { OrdersEffect.ShowError(msg) }
                }
                is Resource.Loading -> {
                    // уже учтено флагами
                }
            }
        }
    }
}
