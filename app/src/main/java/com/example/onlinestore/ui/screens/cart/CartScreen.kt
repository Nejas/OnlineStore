// 📁 ui/screens/cart/CartScreen.kt
package com.example.onlinestore.ui.screens.cart

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.onlinestore.presentation.screens.cart.viewmodel.CartViewModel

@Composable
fun CartScreen(
    modifier: Modifier = Modifier,
    viewModel: CartViewModel = hiltViewModel(),
    onCheckoutClick: () -> Unit = {},
    onContinueShopping: () -> Unit = {},
    onProductClick: (String) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Корзина",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Товары в корзине будут здесь",
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Button(
            onClick = onCheckoutClick,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Перейти к оформлению")
        }

        Button(
            onClick = onContinueShopping
        ) {
            Text("Продолжить покупки")
        }
    }
}