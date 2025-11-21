package com.example.onlinestore.domain.models

enum class PaymentMethodType {
    CARD,
    CASH,
    SBP,
}

data class PaymentMethod(
    val id: String,
    val type: PaymentMethodType,
    val name: String,
    val cardLastFour: String? = null,
    val cardBrand: String? = null,
    val isDefault: Boolean = false,
    val isEnabled: Boolean = true
) {
    val displayName: String
        get() = when (type) {
            PaymentMethodType.CARD -> {
                val brand = cardBrand?.let { " ($it)" } ?: ""
                "$name$brand ${cardLastFour?.let { "•• $it" } ?: ""}".trim()
            }
            else -> name
        }
}