package com.example.onlinestore.ui.screens.checkout.data

import com.example.onlinestore.ui.mvi.BaseIntent

sealed class CheckoutIntent : BaseIntent {
    data object LoadData : CheckoutIntent()
    data class SelectShippingAddress(val addressId: String) : CheckoutIntent()
    data class SelectPaymentMethod(val paymentId: String) : CheckoutIntent()
    data class UpdateCustomerNote(val note: String) : CheckoutIntent()
    data class UpdateQuantity(val cartItemId: String, val quantity: Int) : CheckoutIntent()
    data class RemoveItem(val cartItemId: String) : CheckoutIntent()
    data object AddAddress : CheckoutIntent()
    data class EditAddress(val addressId: String) : CheckoutIntent()
    data class DeleteAddress(val addressId: String) : CheckoutIntent()
    data class SaveAddress(val addressData: AddressFormData) : CheckoutIntent()
    data class UpdateAddress(val addressId: String, val addressData: AddressFormData) : CheckoutIntent()
    data object DismissAddressDialog : CheckoutIntent()
    data object CreateOrder : CheckoutIntent()
    data class ToggleTermsAccepted(val accepted: Boolean) : CheckoutIntent()
}