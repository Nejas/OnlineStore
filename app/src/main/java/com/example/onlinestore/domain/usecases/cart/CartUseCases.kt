package com.example.onlinestore.domain.usecases.cart

import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.repository.ICartRepository
import javax.inject.Inject

class CartUseCases @Inject constructor(
    val repository: ICartRepository
) {
    class AddToCartById @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(
            productId: String,
            variantId: String? = null,
            quantity: Int = 1
        ): Result<CartItem> {
            return repository.addToCart(productId, variantId, quantity)
        }
    }

    class AddProductToCart @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(
            product: Product,
            selectedVariantIndex: Int = 0,
            quantity: Int = 1
        ): Result<CartItem> {
            val variantId = if (product.variants.isNotEmpty()) {
                product.variants[selectedVariantIndex].id
            } else {
                null
            }

            return repository.addToCart(
                productId = product.id,
                variantId = variantId,
                quantity = quantity
            )
        }
    }

    // Остальные use cases остаются такими же
    class GetCartItems @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(): Result<List<CartItem>> {
            return repository.getCartItems()
        }
    }

    class UpdateCartItem @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(cartItemId: String, quantity: Int): Result<CartItem> {
            return repository.updateCartItem(cartItemId, quantity)
        }
    }

    class RemoveFromCart @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(cartItemId: String): Result<Boolean> {
            return repository.removeFromCart(cartItemId)
        }
    }

    class GetCartTotal @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(): Result<Double> {
            return repository.getCartTotal()
        }
    }

    class GetCartItemsCount @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(): Result<Int> {
            return repository.getCartItemsCount()
        }
    }

    class ClearCart @Inject constructor(
        private val repository: ICartRepository
    ) {
        suspend operator fun invoke(): Result<Boolean> {
            return repository.clearCart()
        }
    }
}