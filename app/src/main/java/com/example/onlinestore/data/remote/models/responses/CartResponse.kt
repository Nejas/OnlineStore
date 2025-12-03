package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.CartItem
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CartResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "cart") val cart: CartData? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class CartData(
    @Json(name = "cart_id") val cartId: String,
    @Json(name = "user_id") val userId: String,
    @Json(name = "items") val items: List<CartItemData>,
    @Json(name = "summary") val summary: CartSummary
)

@JsonClass(generateAdapter = true)
data class CartItemData(
    @Json(name = "cart_item_id") val cartItemId: String,
    @Json(name = "quantity") val quantity: Int,
    @Json(name = "added_at") val addedAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null,
    @Json(name = "product") val product: CartProduct,
    @Json(name = "variant") val variant: CartVariant? = null,
    @Json(name = "pricing") val pricing: CartPricing,
    @Json(name = "stock_info") val stockInfo: CartStockInfo? = null
){
    fun toDomain(): CartItem {
        return CartItem(
            id = this.cartItemId,
            productId = this.product.productId,
            productName = this.product.name,
            productImage = this.product.mainImageUrl ?: "",
            variantId = this.variant?.variantId,
            size = this.variant?.size?.sizeValue,
            color = this.variant?.color?.name,
            price = this.pricing.unitPrice,
            quantity = this.quantity
        )
    }
}

@JsonClass(generateAdapter = true)
data class CartProduct(
    @Json(name = "product_id") val productId: String,
    @Json(name = "name") val name: String,
    @Json(name = "main_image_url") val mainImageUrl: String? = null,
    @Json(name = "base_price") val basePrice: Double? = null,
    @Json(name = "short_description") val shortDescription: String? = null,
    @Json(name = "is_active") val isActive: Boolean = true
)

@JsonClass(generateAdapter = true)
data class CartVariant(
    @Json(name = "variant_id") val variantId: String? = null,
    @Json(name = "size") val size: CartSize? = null,
    @Json(name = "color") val color: CartColor? = null,
    @Json(name = "price_adjustment") val priceAdjustment: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class CartSize(
    @Json(name = "size_value") val sizeValue: String? = null
)

@JsonClass(generateAdapter = true)
data class CartColor(
    @Json(name = "name") val name: String? = null
)

@JsonClass(generateAdapter = true)
data class CartPricing(
    @Json(name = "unit_price") val unitPrice: Double,
    @Json(name = "item_total") val itemTotal: Double
)

@JsonClass(generateAdapter = true)
data class CartStockInfo(
    @Json(name = "available") val available: Int,
    @Json(name = "can_order") val canOrder: Boolean
)
@JsonClass(generateAdapter = true)
data class CartItemResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "cart_item") val cart_item: CartItemData? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "error") val error: String? = null
)
@JsonClass(generateAdapter = true)
data class CartSummary(
    @Json(name = "total_items") val totalItems: Int,
    @Json(name = "total_unique_items") val totalUniqueItems: Int,
    @Json(name = "subtotal") val subtotal: Double,
    @Json(name = "estimated_tax") val estimatedTax: Double = 0.0,
    @Json(name = "shipping_cost") val shippingCost: Double = 0.0,
    @Json(name = "final_amount") val finalAmount: Double
)