package com.example.onlinestore.domain.usecases.cart

import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.domain.repository.ICartRepository
import kotlin.Result
import javax.inject.Inject
class ClearCartUseCase @Inject constructor(
    private val cartRepository: ICartRepository
) {
    suspend operator fun invoke(): Result<Boolean> {
        return cartRepository.clearCart()
    }
}
class GetCartItemsUseCase @Inject constructor(
    private val cartRepository: ICartRepository
) {
    suspend operator fun invoke(): Result<List<CartItem>> {
        return cartRepository.getCartItems()
    }
}

class AddToCartUseCase @Inject constructor(
    private val cartRepository: ICartRepository
) {
    suspend operator fun invoke(productId: String, variantId: String? = null, quantity: Int = 1): Result<CartItem> {
        return cartRepository.addToCart(productId, variantId, quantity)
    }
}

class UpdateCartItemUseCase @Inject constructor(
    private val cartRepository: ICartRepository
) {
    suspend operator fun invoke(cartItemId: String, quantity: Int): Result<CartItem> {
        return cartRepository.updateCartItem(cartItemId, quantity)
    }
}

class RemoveFromCartUseCase @Inject constructor(
    private val cartRepository: ICartRepository
) {
    suspend operator fun invoke(cartItemId: String): Result<Boolean> {
        return cartRepository.removeFromCart(cartItemId)
    }
}

class GetCartTotalUseCase @Inject constructor(
    private val cartRepository: ICartRepository
) {
    suspend operator fun invoke(): Result<Double> {
        return cartRepository.getCartTotal()
    }
}

class GetCartItemsCountUseCase @Inject constructor(
    private val cartRepository: ICartRepository
) {
    suspend operator fun invoke(): Result<Int> {
        return cartRepository.getCartItemsCount()
    }
}