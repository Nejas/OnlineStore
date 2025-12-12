package com.example.onlinestore.ui.screens.checkout.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.onlinestore.ui.screens.checkout.data.AddressDialogState
import com.example.onlinestore.ui.screens.checkout.data.AddressFormData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAddressDialog(
    dialogState: AddressDialogState,
    onDismiss: () -> Unit,
    onSave: (AddressFormData) -> Unit,
    modifier: Modifier = Modifier
) {
    var addressData by remember {
        mutableStateOf(
            when (dialogState) {
                is AddressDialogState.Add -> dialogState.addressData
                is AddressDialogState.Edit -> dialogState.addressData
            }
        )
    }

    val isFormValid = addressData.recipientName.isNotBlank() &&
            addressData.recipientPhone.isNotBlank() &&
            addressData.city.isNotBlank() &&
            addressData.street.isNotBlank() &&
            addressData.house.isNotBlank()

    AlertDialog(
        properties = DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true
        ),        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (dialogState) {
                    is AddressDialogState.Add -> "Добавить новый адрес"
                    is AddressDialogState.Edit -> "Редактировать адрес"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Тип адреса
                item {
                    Text(
                        text = "Тип адреса",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = addressData.addressType == "shipping",
                            onClick = { addressData = addressData.copy(addressType = "shipping") },
                            label = { Text("Доставка") }
                        )
                        FilterChip(
                            selected = addressData.addressType == "pickup",
                            onClick = { addressData = addressData.copy(addressType = "pickup") },
                            label = { Text("Самовывоз") }
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = addressData.recipientName,
                        onValueChange = { addressData = addressData.copy(recipientName = it) },
                        label = { Text("ФИО получателя") },
                        placeholder = { Text("Иванов Иван Иванович") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = addressData.recipientPhone,
                        onValueChange = { addressData = addressData.copy(recipientPhone = it) },
                        label = { Text("Телефон") },
                        placeholder = { Text("+7 (900) 123-45-67") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = addressData.country,
                            onValueChange = { addressData = addressData.copy(country = it) },
                            label = { Text("Страна") },
                            placeholder = { Text("Россия") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = addressData.region,
                            onValueChange = { addressData = addressData.copy(region = it) },
                            label = { Text("Регион") },
                            placeholder = { Text("Московская область") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = addressData.city,
                            onValueChange = { addressData = addressData.copy(city = it) },
                            label = { Text("Город") },
                            placeholder = { Text("Москва") },
                            modifier = Modifier.weight(2f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = addressData.postalCode,
                            onValueChange = { addressData = addressData.copy(postalCode = it) },
                            label = { Text("Индекс") },
                            placeholder = { Text("123456") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = addressData.street,
                            onValueChange = { addressData = addressData.copy(street = it) },
                            label = { Text("Улица") },
                            placeholder = { Text("Ленина") },
                            modifier = Modifier.weight(2f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = addressData.house,
                            onValueChange = { addressData = addressData.copy(house = it) },
                            label = { Text("Дом") },
                            placeholder = { Text("10") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = addressData.building,
                            onValueChange = { addressData = addressData.copy(building = it) },
                            label = { Text("Корпус/строение") },
                            placeholder = { Text("1") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = addressData.apartment,
                            onValueChange = { addressData = addressData.copy(apartment = it) },
                            label = { Text("Квартира") },
                            placeholder = { Text("25") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }

                if (addressData.addressType == "shipping" || addressData.addressType == "both") {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Checkbox(
                                checked = addressData.isDefaultShipping,
                                onCheckedChange = { addressData = addressData.copy(isDefaultShipping = it) }
                            )
                            Text(
                                text = "Использовать для доставки по умолчанию",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

            }
        },
        confirmButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text("Отмена", fontSize = 14.sp)
                }
                Button(
                    onClick = { onSave(addressData) },
                    enabled = isFormValid,
                    elevation = null
                ) {
                    Text("Сохранить", fontSize = 14.sp)
                }
            }
        },
        modifier = modifier
    )
}