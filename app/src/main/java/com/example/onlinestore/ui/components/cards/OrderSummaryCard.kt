package com.example.onlinestore.ui.components.cards
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.onlinestore.ui.screens.checkout.data.CheckoutState

@Composable
fun OrderSummaryCard(
    state: CheckoutState.Content,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Итоги заказа",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            HorizontalDivider()

            SummaryRow(
                label = "Товары (${state.cartItems.sumOf { it.quantity }} шт.)",
                value = "${state.itemsTotal.toInt()} ₽"
            )

            SummaryRow(
                label = "Доставка",
                value = if (state.shippingCost > 0) "${state.shippingCost.toInt()} ₽" else "Бесплатно"
            )

            if (state.discount > 0) {
                SummaryRow(
                    label = "Скидка",
                    value = "-${state.discount.toInt()} ₽",
                    valueColor = MaterialTheme.colorScheme.error
                )
            }

            HorizontalDivider()

            SummaryRow(
                label = "Итого к оплате",
                value = "${state.totalAmount.toInt()} ₽",
                labelStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                valueStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                valueColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: String,
    labelStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyMedium,
    valueStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyMedium,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = labelStyle,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = valueStyle,
            color = valueColor
        )
    }
}