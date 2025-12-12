package com.example.onlinestore.ui.screens.checkout


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.onlinestore.ui.components.EmptyState
import com.example.onlinestore.ui.components.FullScreenLoading
import com.example.onlinestore.ui.components.LoadingIndicator
import com.example.onlinestore.ui.components.cards.AddressSelectionCard
import com.example.onlinestore.ui.components.cards.CommentCard
import com.example.onlinestore.ui.components.cards.OrderSummaryCard
import com.example.onlinestore.ui.components.cards.PaymentMethodsCard
import com.example.onlinestore.ui.components.cards.ProductsPreviewCard
import com.example.onlinestore.ui.components.cards.TermsCard
import com.example.onlinestore.ui.screens.checkout.data.AddressDialogState
import com.example.onlinestore.ui.screens.checkout.data.CheckoutEffect
import com.example.onlinestore.ui.screens.checkout.data.CheckoutIntent
import com.example.onlinestore.ui.screens.checkout.data.CheckoutState
import com.example.onlinestore.ui.screens.checkout.dialogs.AddEditAddressDialog
import com.example.onlinestore.ui.screens.checkout.viewmodel.CheckoutViewModel
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: CheckoutViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onOrderCreated: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val addressDialogState by viewModel.addressDialogState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is CheckoutEffect.NavigateBack -> onBackClick()
                is CheckoutEffect.OrderCreated -> onOrderCreated(effect.orderId)
                is CheckoutEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                is CheckoutEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    addressDialogState?.let { dialogState ->
        AddEditAddressDialog(
            dialogState = dialogState,
            onDismiss = { viewModel.processIntent(CheckoutIntent.DismissAddressDialog) },
            onSave = { addressData ->
                when (dialogState) {
                    is AddressDialogState.Add -> {
                        viewModel.processIntent(CheckoutIntent.SaveAddress(addressData))
                    }
                    is AddressDialogState.Edit -> {
                        viewModel.processIntent(
                            CheckoutIntent.UpdateAddress(dialogState.addressId, addressData)
                        )
                    }
                }
            },
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
    }

    Scaffold(
        bottomBar = {
            val contentState = state as? CheckoutState.Content
            if (contentState != null) {
                CheckoutBottomBar(

                    state = contentState,
                    onCreateOrder = { viewModel.processIntent(CheckoutIntent.CreateOrder) },
                    modifier = Modifier
                        .height(108.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (state) {
                is CheckoutState.Loading -> {
                    FullScreenLoading(message = "Загрузка данных...")
                }
                is CheckoutState.Content -> {
                    val contentState = state as CheckoutState.Content

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Товары
                        item {
                            ProductsPreviewCard(
                                items = contentState.cartItems,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Адрес доставки
                        item {
                            AddressSelectionCard(
                                title = "Адрес доставки",
                                addresses = contentState.userAddresses,
                                selectedAddressId = contentState.selectedShippingAddressId,
                                emptyMessage = "Добавьте адрес для доставки",
                                onSelect = { id ->
                                    viewModel.processIntent(
                                        CheckoutIntent.SelectShippingAddress(id)
                                    )
                                },
                                onAddClick = {
                                    viewModel.processIntent(CheckoutIntent.AddAddress)
                                },
                                onEditClick = { id ->
                                    viewModel.processIntent(CheckoutIntent.EditAddress(id))
                                },
                                onDeleteClick = { id ->
                                    viewModel.processIntent(CheckoutIntent.DeleteAddress(id))
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            PaymentMethodsCard(
                                paymentMethods = contentState.paymentMethods,
                                selectedPaymentId = contentState.selectedPaymentMethodId,
                                onSelectPaymentMethod = { paymentId ->
                                    viewModel.processIntent(
                                        CheckoutIntent.SelectPaymentMethod(paymentId)
                                    )
                                }
                            )
                        }

                        // Комментарий
                        item {
                            var note by remember { mutableStateOf(contentState.customerNote) }

                            CommentCard(
                                note = note,
                                onNoteChange = {
                                    note = it
                                    viewModel.processIntent(
                                        CheckoutIntent.UpdateCustomerNote(it)
                                    )
                                }
                            )
                        }

                        // Итоги
                        item {
                            OrderSummaryCard(state = contentState)
                        }

                        // Соглашение
                        item {
                            TermsCard(
                                accepted = contentState.acceptedTerms,
                                onToggle = { accepted ->
                                    viewModel.processIntent(
                                        CheckoutIntent.ToggleTermsAccepted(accepted)
                                    )
                                }
                            )
                        }
                    }
                }
                is CheckoutState.Error -> {
                    val errorState = state as CheckoutState.Error
                    EmptyState(
                        message = errorState.message,
                        onAction = { viewModel.processIntent(CheckoutIntent.LoadData) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is CheckoutState.Empty -> {
                    EmptyState(
                        message = "Корзина пуста",
                        onAction = { viewModel.processIntent(CheckoutIntent.LoadData) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}


@Composable
fun CheckoutBottomBar(
    state: CheckoutState.Content,
    onCreateOrder: () -> Unit,
    modifier: Modifier = Modifier
) {


    BottomAppBar(modifier = modifier){
            Button(
                onClick = onCreateOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = state.isFormValid && !state.isCreatingOrder,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (state.isCreatingOrder) {
                    LoadingIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "Оформить заказ за ${state.totalAmount.toInt()} ₽",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
    }
}