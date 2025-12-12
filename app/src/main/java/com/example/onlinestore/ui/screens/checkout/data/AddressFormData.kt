package com.example.onlinestore.ui.screens.checkout.data
sealed class AddressDialogState {
    data class Add(val addressData: AddressFormData) : AddressDialogState()
    data class Edit(val addressId: String, val addressData: AddressFormData) : AddressDialogState()
}
data class AddressFormData(
    val recipientName: String = "",
    val recipientPhone: String = "",
    val country: String = "Россия",
    val region: String = "",
    val city: String = "",
    val street: String = "",
    val house: String = "",
    val building: String = "",
    val apartment: String = "",
    val postalCode: String = "",
    val addressType: String = "shipping",
    val isDefaultShipping: Boolean = false,
)