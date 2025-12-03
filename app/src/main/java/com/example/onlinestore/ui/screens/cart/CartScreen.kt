package com.example.onlinestore.ui.screens.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.ui.components.*
import com.example.onlinestore.ui.screens.cart.data.CartState
import com.example.onlinestore.ui.screens.cart.viewmodel.CartEffect
import com.example.onlinestore.ui.screens.cart.viewmodel.CartIntent
import com.example.onlinestore.ui.screens.cart.viewmodel.CartViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CartScreen(
    viewModel: CartViewModel = hiltViewModel(),
    onCheckoutClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is CartEffect.NavigateBack -> onBackClick()
                is CartEffect.NavigateToCheckout -> onCheckoutClick()
                is CartEffect.ShowMessage -> {
                    // TODO: Показать Snackbar
                }
                is CartEffect.ShowError -> {
                    // TODO: Показать Snackbar с ошибкой
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CartTopBar(
                state = state,
                onClearCart = { viewModel.processIntent(CartIntent.ClearCart) }
            )
        },
        bottomBar = {
            when (state) {
                is CartState.Content -> {
                    val contentState = state as CartState.Content
                    if (!contentState.isEmpty) {
                        CartBottomBar(
                            total = contentState.totalPrice,
                            itemsCount = contentState.totalItems,
                            onCheckoutClick = { viewModel.processIntent(CartIntent.NavigateToCheckout) }
                        )
                    }
                }
                else -> {}
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (state) {
                is CartState.Loading -> {
                    FullScreenLoading(message = "Загрузка корзины...")
                }
                is CartState.Empty -> {
                    EmptyCartView(
                        onContinueShopping = onBackClick
                    )
                }
                is CartState.Content -> {
                    val contentState = state as CartState.Content
                    if (contentState.isEmpty) {
                        EmptyCartView(onContinueShopping = onBackClick)
                    } else {
                        CartContent(
                            items = contentState.items,
                            onProductClick = onProductClick, // Передаем клик на товар
                            onUpdateQuantity = { cartItemId, quantity ->
                                viewModel.processIntent(CartIntent.UpdateQuantity(cartItemId, quantity))
                            },
                            onRemoveItem = { cartItemId ->
                                viewModel.processIntent(CartIntent.RemoveItem(cartItemId))
                            },
                            onIncrement = { cartItemId ->
                                viewModel.processIntent(CartIntent.IncrementQuantity(cartItemId))
                            },
                            onDecrement = { cartItemId ->
                                viewModel.processIntent(CartIntent.DecrementQuantity(cartItemId))
                            }
                        )
                    }
                }
                is CartState.Error -> {
                    val errorState = state as CartState.Error
                    FullScreenError(
                        message = errorState.message,
                        onRetry = { viewModel.processIntent(CartIntent.LoadCart) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartTopBar(
    state: CartState,
    onClearCart: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.ShoppingCart,
                    contentDescription = "Корзина",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Корзина",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        },

        actions = {
            if (state is CartState.Content && !state.isEmpty) {
                IconButton(
                    onClick = onClearCart,
                    enabled = true
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Очистить корзину",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    )
}

@Composable
fun CartContent(
    items: List<CartItem>,
    onProductClick: (String) -> Unit, // Добавляем параметр
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.id }) { item ->
            CartItemCard(
                item = item,
                onProductClick = { onProductClick(item.productId) }, // Передаем клик
                onUpdateQuantity = { quantity -> onUpdateQuantity(item.id, quantity) },
                onRemoveItem = { onRemoveItem(item.id) },
                onIncrement = { onIncrement(item.id) },
                onDecrement = { onDecrement(item.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartItemCard(
    item: CartItem,
    onProductClick: (String) -> Unit,
    onUpdateQuantity: (Int) -> Unit,
    onRemoveItem: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        onClick = { onProductClick(item.productId) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .align(alignment = Alignment.CenterVertically)
            ) {
                AsyncImage(
                    model = item.productImage.ifEmpty { "https://via.placeholder.com/100" },
                    contentDescription = item.productName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.9f),
                            shape = CircleShape
                        )
                        .clickable(
                            onClick = onRemoveItem,
                        )
                        .padding(4.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.size != null || item.color != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item.size?.let { size ->
                            Text(
                                text = "Размер: $size",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        item.color?.let { color ->
                            Text(
                                text = "Цвет: $color",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = "${item.price.toInt()} ₽",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 3.dp)
                )

                QuantitySelector(
                    quantity = item.quantity,
                    onIncrement = onIncrement,
                    onDecrement = onDecrement,
                    modifier = Modifier.fillMaxWidth()
                )

            }
        }
    }
}

@Composable
private fun QuantitySelector(
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onDecrement),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Clear, // Правильная иконка для уменьшения
                contentDescription = "Уменьшить",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }

        // Количество
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Кнопка увеличения (использует onIncrement)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onIncrement),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Увеличить",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CartBottomBar(
    total: Double,
    itemsCount: Int,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        tonalElevation = 8.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "$itemsCount товара",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val totalPrice = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        append("${total.toInt()} ₽")
                    }
                }

                Text(text = totalPrice)
            }

            Button(
                onClick = onCheckoutClick,
                modifier = Modifier.height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = itemsCount > 0
            ) {
                Text(
                    text = if (itemsCount > 0) "Оформить" else "Корзина пуста",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EmptyCartView(
    onContinueShopping: () -> Unit
) {
    EmptyState(
        message = "Корзина пуста\nДобавьте товары, чтобы сделать заказ",
        icon = {
            Icon(
                Icons.Default.ShoppingCart,
                contentDescription = "Пустая корзина",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        },
        actionText = "Продолжить покупки",
        onAction = onContinueShopping,
        modifier = Modifier.fillMaxSize()
    )
}
