package com.example.onlinestore.ui.screens.home.viewmodel

import com.example.onlinestore.ui.mvi.BaseEffect

sealed class HomeEffect : BaseEffect {
    // 🧭 Навигация
    data class NavigateToProductDetail(val productId: String) : HomeEffect()

    // 💬 UI сообщения
    data class ShowError(val message: String) : HomeEffect()
    data class ShowMessage(val message: String) : HomeEffect()
}