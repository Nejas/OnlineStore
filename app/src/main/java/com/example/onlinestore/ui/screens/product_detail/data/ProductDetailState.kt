package com.example.onlinestore.ui.screens.product_detail.data


import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.models.ProductVariant
import com.example.onlinestore.ui.mvi.BaseState

data class ProductDetailState(
    val product: Product? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedVariantIndex: Int = 0,
    val selectedColor: String? = null,
    val selectedSize: String? = null,
    val quantity: Int = 1
): BaseState
{
    val currentVariant: ProductVariant?
        get() = product?.variants?.getOrNull(selectedVariantIndex)

    val currentPrice: Double
        get() {
            val basePrice = product?.price ?: 0.0
            val variantAdjustment = currentVariant?.priceAdjustment ?: 0.0
            return basePrice + variantAdjustment
        }

    val totalPrice: Double
        get() = currentPrice * quantity

    val availableColors: List<String>
        get() = product?.variants
            ?.mapNotNull { it.color }
            ?.distinct()
            ?: emptyList()

    val availableSizes: List<String>
        get() = product?.variants
            ?.mapNotNull { it.size }
            ?.distinct()
            ?: emptyList()
}