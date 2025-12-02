package com.example.onlinestore.ui.screens.product_detail.viewmodel

import com.example.onlinestore.ui.mvi.BaseIntent

sealed class ProductDetailIntent: BaseIntent {
    object LoadProduct : ProductDetailIntent()
    object Retry : ProductDetailIntent()
    object AddToCart : ProductDetailIntent()
    object ToggleFavorite : ProductDetailIntent()
    data class SelectVariant(val variantIndex: Int) : ProductDetailIntent()
    data class SelectColor(val color: String) : ProductDetailIntent()
    data class SelectSize(val size: String) : ProductDetailIntent()
    data class ChangeQuantity(val quantity: Int) : ProductDetailIntent()
}