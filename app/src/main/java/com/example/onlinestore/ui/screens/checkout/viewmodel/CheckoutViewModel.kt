package com.example.onlinestore.ui.screens.checkout.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.data.local.datastore.UserPreferences
import com.example.onlinestore.domain.models.*
import com.example.onlinestore.domain.usecases.cart.CartUseCases
import com.example.onlinestore.domain.usecases.order.OrderUseCases
import com.example.onlinestore.domain.usecases.user.AddressUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.checkout.data.AddressDialogState
import com.example.onlinestore.ui.screens.checkout.data.AddressFormData
import com.example.onlinestore.ui.screens.checkout.data.CheckoutEffect
import com.example.onlinestore.ui.screens.checkout.data.CheckoutIntent
import com.example.onlinestore.ui.screens.checkout.data.CheckoutState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartUseCases: CartUseCases,
    private val addressUseCases: AddressUseCases,
    private val orderUseCases: OrderUseCases,
    private val userPreferences: UserPreferences
) : BaseViewModel<CheckoutIntent, CheckoutState, CheckoutEffect>() {


    private val _addressDialogState = MutableStateFlow<AddressDialogState?>(null)
    val addressDialogState = _addressDialogState.asStateFlow()

    override fun createInitialState(): CheckoutState = CheckoutState.Loading

    override fun handleIntent(intent: CheckoutIntent) {
        when (intent) {
            is CheckoutIntent.LoadData -> loadData()
            is CheckoutIntent.SelectShippingAddress -> selectShippingAddress(intent.addressId)
            is CheckoutIntent.SelectPaymentMethod -> selectPaymentMethod(intent.paymentId)
            is CheckoutIntent.UpdateCustomerNote -> updateCustomerNote(intent.note)
            is CheckoutIntent.UpdateQuantity -> updateQuantity(intent.cartItemId, intent.quantity)
            is CheckoutIntent.RemoveItem -> removeItem(intent.cartItemId)
            is CheckoutIntent.AddAddress -> showAddAddressDialog()
            is CheckoutIntent.EditAddress -> showEditAddressDialog(intent.addressId)
            is CheckoutIntent.DeleteAddress -> deleteAddress(intent.addressId)
            is CheckoutIntent.SaveAddress -> saveAddress(intent.addressData)
            is CheckoutIntent.UpdateAddress -> updateAddress(intent.addressId, intent.addressData)
            is CheckoutIntent.DismissAddressDialog -> dismissAddressDialog()
            is CheckoutIntent.CreateOrder -> createOrder()
            is CheckoutIntent.ToggleTermsAccepted -> toggleTermsAccepted(intent.accepted)
        }
    }

    init {
        processIntent(CheckoutIntent.LoadData)
    }
    private fun loadData() {
        println("DEBUG: CheckoutViewModel.loadData() вызван")
        viewModelScope.launch {
            setState { CheckoutState.Loading }
            println("DEBUG: Состояние установлено в Loading")
            try {
                println("DEBUG: Получение пользователя...")

                val user = userPreferences.getUser() ?: run {
                    println("DEBUG: Пользователь не найден!")
                    setEffect { CheckoutEffect.ShowError("Пользователь не авторизован") }
                    return@launch
                }
                println("DEBUG: Пользователь: ${user?.userId ?: "НЕТ"}")


                println("DEBUG: Загрузка корзины для userId: ${user.userId}")
                val cartItemsResult = cartUseCases.getCartItems()
                println("DEBUG: Результат корзины: ${cartItemsResult.isSuccess}")
                if (cartItemsResult.isFailure) {
                    setState { CheckoutState.Error("Ошибка загрузки корзины") }
                    return@launch
                }
                val cartItems = cartItemsResult.getOrThrow()

                // ДОБАВЬТЕ ЛОГИРОВАНИЕ:
                println("DEBUG: Корзина загружена, товаров: ${cartItems.size}")

                if (cartItems.isEmpty()) {
                    setState { CheckoutState.Empty }
                    return@launch
                }

                // 2. Загружаем адреса
                val addressesResult = addressUseCases.getUserAddresses(user.userId)

                // ДОБАВЬТЕ ЛОГИРОВАНИЕ:
                println("DEBUG: Результат загрузки адресов: $addressesResult")

                val addresses = when (addressesResult) {
                    is Resource.Success -> {
                        val data = addressesResult.data ?: emptyList()
                        println("DEBUG: Адресов получено: ${data.size}")
                        data
                    }
                    is Resource.Error -> {
                        println("DEBUG: Ошибка загрузки адресов: ${addressesResult.message}")
                        setState { CheckoutState.Error(addressesResult.message ?: "Ошибка загрузки адресов") }
                        return@launch
                    }
                    else -> {
                        println("DEBUG: Адреса в состоянии Loading")
                        emptyList()
                    }
                }

                // 3. Получаем способы оплаты
                val paymentMethods = PaymentMethod.getDefaultMethods()
                println("DEBUG: Методов оплаты: ${paymentMethods.size}")

                // Рассчитываем итоги
                val itemsTotal = cartItems.sumOf { it.totalPrice }
                val shippingCost = calculateShippingCost(itemsTotal)
                val total = itemsTotal + shippingCost

                // Выбираем адреса по умолчанию
                val defaultShippingAddress = addresses.find { it.isDefaultShipping }
                println("DEBUG: Установка состояния Content")

                setState {
                    CheckoutState.Content(
                        cartItems = cartItems,
                        userAddresses = addresses,
                        paymentMethods = paymentMethods,
                        selectedShippingAddressId = defaultShippingAddress?.id,
                        selectedPaymentMethodId = paymentMethods.firstOrNull()?.id,
                        itemsTotal = itemsTotal,
                        shippingCost = shippingCost,
                        totalAmount = total
                    )
                }

                println("DEBUG: Состояние установлено успешно")

            } catch (e: Exception) {
                println("DEBUG: Исключение при загрузке: ${e.message}")
                e.printStackTrace()
                setState { CheckoutState.Error(e.message ?: "Ошибка загрузки данных") }
                setEffect { CheckoutEffect.ShowError("Не удалось загрузить данные") }
            }
        }
    }

    private fun calculateShippingCost(itemsTotal: Double): Double {
        return if (itemsTotal > 3000) 0.0 else 300.0
    }

    private fun selectShippingAddress(addressId: String) {
        setState {
            if (this is CheckoutState.Content) {
                copy(selectedShippingAddressId = addressId)
            } else {
                this
            }
        }
    }



    private fun selectPaymentMethod(paymentId: String) {
        setState {
            if (this is CheckoutState.Content) {
                copy(selectedPaymentMethodId = paymentId)
            } else {
                this
            }
        }
    }

    private fun updateCustomerNote(note: String) {
        setState {
            if (this is CheckoutState.Content) {
                copy(customerNote = note)
            } else {
                this
            }
        }
    }

    private fun updateQuantity(cartItemId: String, quantity: Int) {
        viewModelScope.launch {
            cartUseCases.updateCartItem(cartItemId, quantity)
                .onSuccess { loadData() }
                .onFailure { error ->
                    setEffect { CheckoutEffect.ShowError("Ошибка обновления количества: ${error.message ?: "Неизвестная ошибка"}") }
                }
        }
    }

    private fun removeItem(cartItemId: String) {
        viewModelScope.launch {
            cartUseCases.removeFromCart(cartItemId)
                .onSuccess { loadData() }
                .onFailure { error ->
                    setEffect { CheckoutEffect.ShowError("Ошибка удаления: ${error.message ?: "Неизвестная ошибка"}") }
                }
        }
    }

    private fun showAddAddressDialog() {
        _addressDialogState.value = AddressDialogState.Add(
            addressData = AddressFormData(
                addressType = "shipping"
            )
        )
    }



    private fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            when (val result = addressUseCases.deleteAddress(addressId)) {
                is Resource.Success -> {
                    loadData()
                    setEffect { CheckoutEffect.ShowMessage("Адрес удален") }
                }
                is Resource.Error -> {
                    setEffect { CheckoutEffect.ShowError("Ошибка удаления адреса: ${result.message}") }
                }
                else -> {}
            }
        }
    }

    private fun saveAddress(addressData: AddressFormData) {
        viewModelScope.launch {
            val user = userPreferences.getUser() ?: run {
                setEffect { CheckoutEffect.ShowError("Пользователь не авторизован") }
                return@launch
            }

            val newAddress = UserAddress(
                id = "",
                userId = user.userId,
                addressType = addressData.addressType, // Используем addressType из формы
                isDefaultShipping = addressData.isDefaultShipping,
                recipientName = addressData.recipientName,
                recipientPhone = addressData.recipientPhone,
                country = addressData.country,
                region = addressData.region.ifEmpty { null },
                city = addressData.city,
                street = addressData.street,
                house = addressData.house,
                building = addressData.building.ifEmpty { null },
                apartment = addressData.apartment.ifEmpty { null },
                postalCode = addressData.postalCode.ifEmpty { null },
                isActive = true
            )

            when (val result = addressUseCases.addAddress(newAddress)) {
                is Resource.Success -> {
                    loadData()
                    _addressDialogState.value = null
                    setEffect { CheckoutEffect.ShowMessage("Адрес добавлен") }
                }
                is Resource.Error -> {
                    setEffect { CheckoutEffect.ShowError("Ошибка добавления адреса: ${result.message}") }
                }
                else -> {}
            }
        }
    }

    private fun updateAddress(addressId: String, addressData: AddressFormData) {
        viewModelScope.launch {
            val user = userPreferences.getUser() ?: run {
                setEffect { CheckoutEffect.ShowError("Пользователь не авторизован") }
                return@launch
            }

            // Получаем существующий адрес чтобы сохранить данные если нужно
            val currentState = state.value
            val existingAddress = if (currentState is CheckoutState.Content) {
                currentState.userAddresses.find { it.id == addressId }
            } else null

            val updatedAddress = UserAddress(
                id = addressId,
                userId = user.userId,
                addressType = addressData.addressType,
                isDefaultShipping = addressData.isDefaultShipping,
                recipientName = addressData.recipientName,
                recipientPhone = addressData.recipientPhone,
                country = addressData.country,
                region = addressData.region.ifEmpty { null },
                city = addressData.city,
                street = addressData.street,
                house = addressData.house,
                building = addressData.building.ifEmpty { null },
                apartment = addressData.apartment.ifEmpty { null },
                postalCode = addressData.postalCode.ifEmpty { null },
                isActive = true
            )

            when (val result = addressUseCases.updateAddress(updatedAddress)) {
                is Resource.Success -> {
                    loadData()
                    _addressDialogState.value = null
                    setEffect { CheckoutEffect.ShowMessage("Адрес обновлен") }
                }
                is Resource.Error -> {
                    setEffect { CheckoutEffect.ShowError("Ошибка обновления адреса: ${result.message}") }
                }
                else -> {}
            }
        }
    }

    private fun showEditAddressDialog(addressId: String) {
        val currentState = state.value
        if (currentState !is CheckoutState.Content) {
            setEffect { CheckoutEffect.ShowError("Некорректное состояние") }
            return
        }

        val address = currentState.userAddresses.find { it.id == addressId }
        if (address == null) {
            setEffect { CheckoutEffect.ShowError("Адрес не найден") }
            return
        }

        _addressDialogState.value = AddressDialogState.Edit(
            addressId = addressId,
            addressData = AddressFormData(
                recipientName = address.recipientName,
                recipientPhone = address.recipientPhone,
                country = address.country,
                region = address.region ?: "",
                city = address.city,
                street = address.street,
                house = address.house,
                building = address.building ?: "",
                apartment = address.apartment ?: "",
                postalCode = address.postalCode ?: "",
                addressType = address.addressType,
                isDefaultShipping = address.isDefaultShipping,
            )
        )
    }

    private fun dismissAddressDialog() {
        _addressDialogState.value = null
    }

    private fun createOrder() {
        viewModelScope.launch {
            val currentState = state.value
            if (currentState !is CheckoutState.Content) {
                setEffect { CheckoutEffect.ShowError("Некорректное состояние") }
                return@launch
            }

            if (!currentState.isFormValid) {
                setEffect { CheckoutEffect.ShowError("Заполните все обязательные поля") }
                return@launch
            }

            setState { currentState.copy(isCreatingOrder = true) }

            try {

                val result = orderUseCases.createOrder(
                    shippingAddressId = currentState.selectedShippingAddressId!!,
                    paymentMethod = currentState.selectedPaymentMethodId!!,
                    customerNote = currentState.customerNote
                )

                when (result) {
                    is Resource.Success -> {
                        println("DEBUG: createOrder SUCCESS, data = ${result.data}")
                        val orderId = result.data?.id
                        if (orderId != null) {
                            println("DEBUG: createOrder OrderCreated with id = $orderId")
                            setEffect { CheckoutEffect.OrderCreated(orderId) }
                        } else {
                            println("DEBUG: createOrder success BUT orderId is null")
                            setEffect { CheckoutEffect.ShowError("Заказ создан, но ID не получен") }
                        }
                    }
                    is Resource.Error -> {
                        println("DEBUG: createOrder ERROR: ${result.message}")
                        setEffect { CheckoutEffect.ShowError(result.message ?: "Ошибка создания заказа") }
                    }
                    is Resource.Loading -> {
                        println("DEBUG: createOrder LOADING")
                    }
                }
            } catch (e: Exception) {
                setEffect { CheckoutEffect.ShowError("Ошибка создания заказа: ${e.message}") }
            } finally {
                val freshState = state.value
                if (freshState is CheckoutState.Content) {
                    setState { freshState.copy(isCreatingOrder = false) }
                }
            }
        }
    }


    private fun toggleTermsAccepted(accepted: Boolean) {
        setState {
            if (this is CheckoutState.Content) {
                copy(acceptedTerms = accepted)
            } else {
                this
            }
        }
    }
}

