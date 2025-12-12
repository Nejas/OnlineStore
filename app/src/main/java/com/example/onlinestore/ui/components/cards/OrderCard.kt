package com.example.onlinestore.ui.components.cards


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.onlinestore.domain.models.Order
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OrderCard(
    order: Order,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column (
                modifier = Modifier.fillMaxWidth(),
            ) {
                    Text(
                        text = "Заказ № ${order.orderNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = formatOrderDate(order.orderDate),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                OrderStatusChip(status = order.status)
}
            Text(
                text = "Сумма: ${order.finalAmount.toInt()} ₽",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            Text(
                text = "Товаров: ${order.totalItems}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Превью товаров (использует CartItem)
            ProductsPreviewCard(
                items = order.items.map { it.toCartItem() },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun OrderStatusChip(status: String) {
    val (label, color) = when (status) {
        "new" -> "Новый" to MaterialTheme.colorScheme.primary
        "processing" -> "В обработке" to MaterialTheme.colorScheme.tertiary
        "shipped" -> "Отправлен" to MaterialTheme.colorScheme.secondary
        "delivered" -> "Доставлен" to MaterialTheme.colorScheme.primary
        "cancelled" -> "Отменён" to MaterialTheme.colorScheme.error
        else -> status to MaterialTheme.colorScheme.outline
    }

    AssistChip(
        onClick = {},
        label = { Text(label) },
        leadingIcon = {

        },
        colors = AssistChipDefaults.assistChipColors(
            labelColor = color,
            leadingIconContentColor = color
        ),
        border = BorderStroke(color = color, width = 4.dp)
    )
}

private fun formatOrderDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
