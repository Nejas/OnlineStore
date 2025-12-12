package com.example.onlinestore.domain.models

enum class PaymentMethodType {
    CARD,
    CASH,
    SBP,
    BANK_TRANSFER
}

data class PaymentMethod(
    val id: String,
    val type: PaymentMethodType,
    val name: String,
    val iconRes: String? = null,
    val cardLastFour: String? = null,
    val cardBrand: String? = null,
    val isDefault: Boolean = false,
    val isEnabled: Boolean = true,
    val description: String? = null
) {
    val displayName: String
        get() = when (type) {
            PaymentMethodType.CARD -> {
                val brand = cardBrand?.let { " ($it)" } ?: ""
                "$name$brand ${cardLastFour?.let { "•• $it" } ?: ""}".trim()
            }
            else -> name
        }

    companion object {
        fun getDefaultMethods(): List<PaymentMethod> {
            return listOf(
                PaymentMethod(
                    id = "card",
                    type = PaymentMethodType.CARD,
                    name = "Банковская карта",
                    description = "Оплата картой Visa, Mastercard, МИР"
                ),
                PaymentMethod(
                    id = "sbp",
                    type = PaymentMethodType.SBP,
                    name = "СБП",
                    description = "Быстрый платеж через СБП"
                ),
                PaymentMethod(
                    id = "cash",
                    type = PaymentMethodType.CASH,
                    name = "Наличные",
                    description = "Оплата при получении"
                )
            )
        }
    }
}