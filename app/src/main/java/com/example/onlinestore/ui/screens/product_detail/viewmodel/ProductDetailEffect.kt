package com.example.onlinestore.ui.screens.product_detail.viewmodel

import com.example.onlinestore.ui.mvi.BaseEffect

sealed class ProductDetailEffect: BaseEffect {
    data class ShowMessage(val message: String) : ProductDetailEffect()
    data class ShowError(val message: String) : ProductDetailEffect()
    object NavigateBack : ProductDetailEffect()
}